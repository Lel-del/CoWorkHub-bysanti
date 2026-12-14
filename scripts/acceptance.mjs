// Run only against a dedicated CoWorkHub development instance.
import assert from 'node:assert/strict';
const base = process.env.BASE_URL || 'http://localhost:8080';
let admin, memberToken;
const results = [];
async function request(method, path, body, token = admin) {
    const headers = {};
    if (token) headers.Authorization = 'Bearer ' + token;
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    const res = await fetch(base + path, {
        method, headers, body: body === undefined ? undefined : JSON.stringify(body),
        signal: AbortSignal.timeout(15000)
    });
    const text = await res.text();
    let data = text;
    if (text) try { data = JSON.parse(text); } catch {}
    return { status: res.status, data };
}
async function ok(method, path, body, token = admin) {
    const res = await request(method, path, body, token);
    assert.ok(res.status >= 200 && res.status < 300, method + ' ' + path + ': ' + JSON.stringify(res));
    return res.data;
}
async function test(name, run) {
    try { await run(); results.push({ name, passed: true }); console.log('PASS ' + name); }
    catch (error) { results.push({ name, passed: false, error: error.message }); console.error('FAIL ' + name + ': ' + error.message); }
}
function local(date) {
    const p = n => String(n).padStart(2, '0');
    return date.getFullYear() + '-' + p(date.getMonth() + 1) + '-' + p(date.getDate()) + 'T' + p(date.getHours()) + ':' + p(date.getMinutes()) + ':00';
}
const addMinutes = (date, minutes) => new Date(date.getTime() + minutes * 60000);
function relative(minutes) {
    const date = addMinutes(new Date(), minutes);
    date.setSeconds(0, 0);
    // Si el intervalo cruza medianoche (RN-02: mismo dia), mover al dia siguiente a las 09:00.
    if (addMinutes(date, 30).getDate() !== date.getDate()) {
        date.setDate(date.getDate() + 1);
        date.setHours(9, 0, 0, 0);
    }
    return date;
}
function payload(roomId, memberId, start, duration = 60, services = []) {
    return { roomId, memberId, startTime: local(start), endTime: local(addMinutes(start, duration)), attendees: 1, services };
}
function expect(response, status, code) {
    assert.equal(response.status, status, JSON.stringify(response.data));
    if (code) assert.equal(response.data.codigo, code);
}
try {
    assert.equal((await ok('GET', '/actuator/health', undefined, null)).status, 'UP');
    admin = (await ok('POST', '/auth/login', { username: 'admin', password: 'password' }, null)).token;
    memberToken = (await ok('POST', '/auth/login', { username: 'ana', password: 'password' }, null)).token;
    const stamp = Date.now();
    const site = await ok('POST', '/api/sedes', { name: 'Test ' + stamp, city: 'Cucuta', address: 'Test', openingTime: '00:00:00', closingTime: '23:59:59' });
    const plan = await ok('POST', '/api/planes', { name: 'Test ' + stamp, includedHoursPerMonth: 0, overageDiscount: 0, maxActiveBookings: 30 });
    const rooms = [];
    for (let i = 0; i < 5; i++) rooms.push(await ok('POST', '/api/salas', {
        name: 'Sala ' + i, type: 'MEETING_ROOM', capacity: 8, hourlyRate: 100, active: true, locationId: site.id, equipmentIds: []
    }));
    const members = [];
    for (let i = 0; i < 2; i++) members.push(await ok('POST', '/api/miembros', {
        documentNumber: 'T' + stamp + i, fullName: 'Test ' + i, email: stamp + '-' + i + '@example.test', planId: plan.id, username: 'test' + stamp + i, password: 'password'
    }));
    const extras = await ok('GET', '/api/servicios-adicionales');
    const start = new Date(); start.setDate(start.getDate() + 2); start.setHours(9, 0, 0, 0);
    let booking, cancelled;
    const book = (r, m, date, duration = 60, services = []) => request('POST', '/api/reservas', payload(r.id, m.id, date, duration, services));
    await test('01: crear con dos servicios y costo', async () => {
        const res = await book(rooms[0], members[0], start, 60, extras.slice(0, 2).map(s => ({ serviceId: s.id, quantity: 1 })));
        expect(res, 201); booking = res.data; assert.equal(booking.items.length, 2);
        assert.equal(Number(booking.totalCost), 100 + extras.slice(0, 2).reduce((sum, s) => sum + Number(s.unitPrice), 0));
    });
    await test('02: cruce RN-01', async () => expect(await book(rooms[0], members[1], addMinutes(start, 30)), 409, 'RN-01'));
    await test('03: intervalos contiguos', async () => expect(await book(rooms[0], members[1], addMinutes(start, 60)), 201));
    await test('04: duración y horario inválidos', async () => {
        expect(await book(rooms[1], members[0], start, 45), 409, 'RN-02');
        const beforeOpen = new Date(start); beforeOpen.setHours(7);
        expect(await request('POST', '/api/reservas', payload(1, members[0].id, beforeOpen)), 409, 'RN-03');
    });
    await test('05: cancelar con al menos 24 horas', async () => {
        const b = await book(rooms[1], members[0], relative(1810), 30); expect(b, 201);
        const res = await request('POST', '/api/reservas/' + b.data.id + '/cancelar');
        expect(res, 200); assert.equal(Number(res.data.cancellationFee), 0); cancelled = b.data.id;
    });
    await test('06: cancelar entre 2 y 24 horas', async () => {
        const b = await book(rooms[2], members[0], relative(310), 30); expect(b, 201);
        const res = await request('POST', '/api/reservas/' + b.data.id + '/cancelar');
        expect(res, 200); assert.equal(Number(res.data.cancellationFee), Number(b.data.roomCost) / 2);
    });
    await test('07: cancelar con menos de 2 horas', async () => {
        const b = await book(rooms[3], members[0], relative(70), 30); expect(b, 201);
        expect(await request('POST', '/api/reservas/' + b.data.id + '/cancelar'), 409, 'RN-08');
    });
    await test('08: confirmar cancelada', async () => expect(await request('POST', '/api/reservas/' + cancelled + '/confirmar'), 409, 'RN-09'));
    await test('09: consulta de reserva ajena', async () => expect(await request('GET', '/api/reservas/' + booking.id, undefined, memberToken), 403));
    await test('10: JWT ausente y alterado', async () => {
        expect(await request('GET', '/api/sedes', undefined, null), 401);
        expect(await request('GET', '/api/sedes', undefined, admin.slice(0, -4) + 'XXXX'), 401);
    });
    await test('11: eliminar sala referenciada', async () => expect(await request('DELETE', '/api/salas/' + rooms[0].id), 409, 'RN-12'));
    await test('12: datos de sede incompletos', async () => expect(await request('POST', '/api/sedes', { city: 'Test', address: 'Test', openingTime: '08:00', closingTime: '18:00' }), 400));
    await test('13: concurrencia, una 201 y una 409', async () => {
        const pair = await Promise.all([book(rooms[4], members[0], start), book(rooms[4], members[1], start)]);
        assert.deepEqual(pair.map(r => r.status).sort(), [201, 409]); assert.equal(pair.find(r => r.status === 409).data.codigo, 'RN-01');
    });
    await test('14: filtro SUSPENDED', async () => {
        const data = await ok('GET', '/api/miembros?estado=SUSPENDED');
        assert.ok(data.length > 0); assert.ok(data.every(m => m.status === 'SUSPENDED'));
    });
} catch (error) {
    console.error('Setup failed: ' + error.message);
    process.exitCode = 1;
}
console.log(JSON.stringify({ total: results.length, passed: results.filter(r => r.passed).length, results }, null, 2));
if (results.length !== 14 || results.some(r => !r.passed)) process.exitCode = 1;
