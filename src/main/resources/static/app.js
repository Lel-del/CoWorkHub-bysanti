const $=id=>document.getElementById(id);
let token=sessionStorage.getItem('cowork-token'), profile=null, current='';
const catalogs={
 sedes:[['name','Nombre'],['city','Ciudad'],['address','Dirección'],['openingTime','Apertura','time'],['closingTime','Cierre','time']],
 salas:[['name','Nombre'],['type','Tipo',['MEETING_ROOM','PRIVATE_OFFICE','DESK']],['capacity','Capacidad','number'],['hourlyRate','Tarifa por hora','number'],['active','Activa',['true','false']],['locationId','ID de sede','number'],['equipmentIds','IDs de equipamiento (coma)','ids']],
 equipamientos:[['name','Nombre']],
 'servicios-adicionales':[['name','Nombre'],['unitPrice','Precio unitario','number']],
 planes:[['name','Nombre'],['includedHoursPerMonth','Horas incluidas','number'],['overageDiscount','Descuento (%)','number'],['maxActiveBookings','Máximo de reservas','number']]
};
const titles={sedes:'Sedes',salas:'Salas',equipamientos:'Equipamiento','servicios-adicionales':'Servicios adicionales',planes:'Planes',miembros:'Miembros',reservas:'Reservas',disponibilidad:'Disponibilidad',consumo:'Consumo mensual'};
const staff=()=>profile&&profile.rol!=='MEMBER', admin=()=>profile&&profile.rol==='ADMIN';
function msg(text,error=false){$('message').textContent=text;$('message').className=error?'error':'';}
async function api(path,method='GET',body){
 const headers={};if(token)headers.Authorization='Bearer '+token;if(body!==undefined)headers['Content-Type']='application/json';
 const res=await fetch(path,{method,headers,body:body===undefined?undefined:JSON.stringify(body)});
 let data;const text=await res.text();try{data=text?JSON.parse(text):null;}catch{data=text;}
 if(!res.ok){if(res.status===401&&path!=='/auth/login')logout();throw Error(data?.error?data.codigo+' · '+data.error:'HTTP '+res.status);}
 return data;
}
function safe(fn){return async()=>{try{await fn();}catch(e){msg(e.message,true);}};}
function button(label,fn,style='secondary'){const b=document.createElement('button');b.type='button';b.textContent=label;b.className=style;b.addEventListener('click',safe(fn));return b;}
function node(tag,text){const n=document.createElement(tag);if(text!==undefined)n.textContent=text;return n;}
function form(fields,values,submit,label='Guardar'){
 const f=node('form');
 for(const [name,title,type='text',optional=false] of fields){const l=node('label',title);let el;
 if(Array.isArray(type)){el=node('select');for(const v of type){const o=node('option',v);o.value=v;el.append(o);}}
 else{el=node('input');el.type=type==='ids'?'text':type;if(type==='number'){el.step='any';el.min='0';}}
 el.name=name;el.required=!optional&&type!=='ids';let v=values?.[name];if(v!==undefined&&v!==null)el.value=Array.isArray(v)?v.join(','):String(v);
 l.append(el);f.append(l);}
 const b=node('button',label);f.append(b);
 f.addEventListener('submit',async e=>{e.preventDefault();try{const out={};
 for(const [name,,type,optional] of fields){let v=f.elements[name].value;if(optional&&v==='')continue;
 out[name]=type==='number'?Number(v):type==='ids'?v.split(',').map(x=>x.trim()).filter(Boolean).map(Number):v==='true'?true:v==='false'?false:v;}
 await submit(out);}catch(err){msg(err.message,true);}});return f;
}
function edit(fields,values,submit){$('editor').replaceChildren(form(fields,values,submit),button('Cancelar',()=>{$('editor').replaceChildren();}));}
function table(data,actions){const rows=Array.isArray(data)?data:[data];$('results').replaceChildren();if(!rows.length||!rows[0]){$('results').append(node('p','Sin resultados'));return;}
 const wrap=node('div');wrap.className='table-wrap';const t=node('table'),head=node('thead'),hr=node('tr'),keys=Object.keys(rows[0]);
 keys.forEach(k=>hr.append(node('th',k)));if(actions)hr.append(node('th','Acciones'));head.append(hr);t.append(head);
 const tbody=node('tbody');for(const r of rows){const tr=node('tr');keys.forEach(k=>tr.append(node('td',typeof r[k]==='object'&&r[k]!==null?JSON.stringify(r[k]):String(r[k]??'—'))));
 if(actions){const td=node('td'),bar=node('div');bar.className='toolbar';actions(r).forEach(x=>bar.append(x));td.append(bar);tr.append(td);}tbody.append(tr);}t.append(tbody);wrap.append(t);$('results').append(wrap);}
function clear(){for(const id of ['filters','actions','editor','results'])$(id).replaceChildren();msg('');}
function query(object){return new URLSearchParams(Object.entries(object).filter(([,v])=>v!==''&&v!==undefined).map(([k,v])=>[k,Array.isArray(v)?v.join(','):String(v)])).toString();}
async function show(section){current=section;clear();$('title').textContent=titles[section];
 if(catalogs[section])await catalog(section);else if(section==='miembros')await members();else if(section==='reservas')await bookings();else if(section==='disponibilidad')availability();else consumption();}
async function catalog(name){const path='/api/'+name,fields=catalogs[name];
 async function load(q={}){table(await api(path+'?'+query(q)),admin()?r=>[
 button('Editar',()=>edit(fields,r,async v=>{await api(path+'/'+r.id,'PUT',v);$('editor').replaceChildren();await load(q);msg('Actualizado');})),
 button('Eliminar',async()=>{if(confirm('¿Eliminar este recurso?')){await api(path+'/'+r.id,'DELETE');await load(q);msg('Eliminado');}},'danger')]:null);}
 if(admin())$('actions').append(button('Nuevo',()=>edit(fields,{},async v=>{await api(path,'POST',v);$('editor').replaceChildren();await load();msg('Creado');}),''));
 if(name==='salas')$('filters').append(form([['sedeId','ID de sede','number',true]],{},load,'Filtrar'));
 await load();}
async function members(){const path='/api/miembros';
 const createFields=[['documentNumber','Documento'],['fullName','Nombre'],['email','Correo','email'],['planId','ID de plan','number'],['username','Usuario'],['password','Contraseña','password']];
 const updateFields=createFields.filter(x=>['fullName','email','planId'].includes(x[0]));
 if(!staff()){table(await api(path+'/'+profile.miembroId));return;}
 async function load(q={}){table(await api(path+'?'+query(q)),r=>[
 button('Editar',()=>edit(updateFields,r,async v=>{await api(path+'/'+r.id,'PUT',v);$('editor').replaceChildren();await load(q);})),
 button(r.status==='ACTIVE'?'Suspender':'Activar',async()=>{await api(path+'/'+r.id+'/'+(r.status==='ACTIVE'?'suspender':'activar'),'PATCH');await load(q);}),
 button('Eliminar',async()=>{if(confirm('¿Eliminar este miembro?')){await api(path+'/'+r.id,'DELETE');await load(q);}},'danger')]);}
 $('filters').append(form([['nombre','Nombre','text',true],['estado','Estado',['','ACTIVE','SUSPENDED'],true]],{},load,'Filtrar'));
 $('actions').append(button('Registrar miembro',()=>edit(createFields,{},async v=>{await api(path,'POST',v);$('editor').replaceChildren();await load();msg('Miembro registrado');}),''));
 await load();}
async function bookings(){const path='/api/reservas',defaultFilter=staff()?{estado:'PENDING'}:{miembroId:profile.miembroId};
 async function load(q=defaultFilter){if(!staff())q.miembroId=profile.miembroId;let data=await api(path+'?'+query(q));table(data,r=>{
 const out=[button('Ver',async()=>table(await api(path+'/'+r.id)))];
 if(r.status==='PENDING'){out.push(button('Agregar servicio',()=>edit([['serviceId','ID servicio','number'],['quantity','Cantidad','number']],{},async v=>{await api(path+'/'+r.id+'/servicios','POST',v);$('editor').replaceChildren();await load(q); })));
 for(const i of r.items??[])out.push(button('Quitar servicio '+i.serviceId,async()=>{await api(path+'/'+r.id+'/servicios/'+i.serviceId,'DELETE');await load(q);}));
 if(staff())out.push(button('Confirmar',async()=>{await api(path+'/'+r.id+'/confirmar','POST');await load(q);}));
 }
 if(r.status==='CONFIRMED'&&staff())out.push(button('Completar',async()=>{await api(path+'/'+r.id+'/completar','POST');await load(q);}));
 if(['PENDING','CONFIRMED'].includes(r.status))out.push(button('Cancelar',async()=>{if(confirm('¿Cancelar reserva?')){const b=await api(path+'/'+r.id+'/cancelar','POST');await load(q);msg('Cargo: '+b.cancellationFee);}},'danger'));return out;});}
 const flds=[['roomId','ID de sala','number'],...(staff()?[['memberId','ID de miembro','number']]:[]),['startTime','Inicio','datetime-local'],['endTime','Fin','datetime-local'],['attendees','Asistentes','number'],['serviceIds','IDs de servicios (coma)','ids']];
 $('actions').append(button('Nueva reserva',()=>edit(flds,{},async v=>{if(!staff())v.memberId=profile.miembroId;v.services=v.serviceIds.map(serviceId=>({serviceId,quantity:1}));delete v.serviceIds;const b=await api(path,'POST',v);$('editor').replaceChildren();await load();msg('Reserva creada. Total: '+b.totalCost);}), ''));
 const filters=staff()?[['miembroId','ID miembro','number',true],['salaId','ID sala','number',true],['fecha','Fecha','date',true],['estado','Estado',['','PENDING','CONFIRMED','COMPLETED','CANCELLED'],true]]:[['estado','Estado',['','PENDING','CONFIRMED','COMPLETED','CANCELLED'],true]];
 $('filters').append(form(filters,defaultFilter,q=>load(q),'Filtrar'));await load();}
function availability(){$('filters').append(form([['sedeId','ID sede','number'],['fecha','Fecha','date'],['horaInicio','Inicio','time'],['horaFin','Fin','time'],['capacidadMinima','Capacidad mínima','number',true],['equipamientoIds','IDs equipamiento','ids',true]],{},async q=>table(await api('/api/disponibilidad?'+query(q))),'Buscar'));}
function consumption(){const fields=[...(staff()?[['id','ID miembro','number']]:[]),['mes','Mes','month']];$('filters').append(form(fields,{},async q=>table(await api('/api/miembros/'+(staff()?q.id:profile.miembroId)+'/consumo?mes='+q.mes)),'Consultar'));}
function logout(){token=null;profile=null;sessionStorage.removeItem('cowork-token');$('login').hidden=false;$('app').hidden=true;$('account').replaceChildren();}
async function enter(){profile=await api('/auth/perfil');$('login').hidden=true;$('app').hidden=false;$('account').replaceChildren(node('span',profile.usuario+' · '+profile.rol),button('Salir',logout));$('nav').replaceChildren();for(const section of Object.keys(titles))$('nav').append(button(titles[section],()=>show(section)));await show('sedes');}
$('login-form').addEventListener('submit',async e=>{e.preventDefault();try{const data=Object.fromEntries(new FormData(e.target));token=(await api('/auth/login','POST',data)).token;sessionStorage.setItem('cowork-token',token);e.target.reset();await enter();}catch(err){msg(err.message,true);}});
if(token)enter().catch(e=>{logout();msg(e.message,true);});
