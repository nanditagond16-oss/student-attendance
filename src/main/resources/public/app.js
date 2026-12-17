const $ = (s, root=document) => root.querySelector(s);
const $$ = (s, root=document) => [...root.querySelectorAll(s)];
const state = { students: [], attendance: [], reports: [], selected: new Map(), toastTimer: null };
const today = new Date().toISOString().slice(0,10);
$('#todayLabel').textContent = new Date().toLocaleDateString(undefined,{weekday:'short',month:'short',day:'numeric'});
$('#markDate').value = today;

function esc(value=''){return String(value).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));}
function initials(name=''){return name.split(/\s+/).filter(Boolean).slice(0,2).map(n=>n[0]).join('').toUpperCase()||'ST';}
function prettyDate(date){if(!date)return '—';const d=new Date(`${date}T00:00:00`);return d.toLocaleDateString(undefined,{month:'short',day:'numeric',year:'numeric'});}
function showToast(message,error=false){const t=$('#toast');t.textContent=message;t.classList.toggle('error',error);t.classList.add('show');clearTimeout(state.toastTimer);state.toastTimer=setTimeout(()=>t.classList.remove('show'),2800);}
async function api(path, options={}){
  const response=await fetch(path,{...options,headers:{...(options.body?{'Content-Type':'application/x-www-form-urlencoded'}:{}),...(options.headers||{})}});
  const data=await response.json().catch(()=>({}));
  if(!response.ok)throw new Error(data.error||'Request failed. Please try again.');return data;
}
function params(values){return new URLSearchParams(Object.entries(values).map(([k,v])=>[k,String(v)])).toString();}
function setView(name){$$('.view').forEach(v=>v.classList.toggle('active',v.id===`view-${name}`));$$('.nav-item').forEach(b=>b.classList.toggle('active',b.dataset.view===name));const titles={dashboard:'Overview',students:'Students',mark:'Mark attendance',history:'Attendance history',reports:'Reports'};$('#crumb').textContent=titles[name]||'Overview';$('#sidebar').classList.remove('open');window.scrollTo({top:0,behavior:'smooth'});if(name==='dashboard')loadDashboard();if(name==='students')loadStudents();if(name==='mark')loadMarking();if(name==='history')loadHistory();if(name==='reports')loadReports();}
$$('[data-view]').forEach(b=>b.addEventListener('click',()=>setView(b.dataset.view)));
$$('[data-goto]').forEach(b=>b.addEventListener('click',()=>setView(b.dataset.goto)));
$('#mobileMenu').addEventListener('click',()=>$('#sidebar').classList.toggle('open'));

async function loadStatus(){try{const s=await api('/api/status');if(s.mode==='demo'){$('#modeBanner').classList.remove('hidden');$('#modeText').textContent=s.message+'; add DB_URL to connect MySQL.';}}catch{}}
async function loadDashboard(){
  try{
    const [d,r,h]=await Promise.all([api('/api/dashboard'),api('/api/reports'),api('/api/attendance')]);
    $('#metricStudents').textContent=d.totalStudents;$('#metricPresent').textContent=d.present;$('#metricAbsent').textContent=d.absent;$('#metricPercent').textContent=Number(d.percentage).toFixed(1).replace(/\.0$/,'');
    $('#chartPercent').textContent=`${Number(d.percentage).toFixed(1).replace(/\.0$/,'')}%`;$('#chartPresent').textContent=d.overallPresent;$('#chartAbsent').textContent=d.overallAbsent;
    const total=Number(d.overallPresent)+Number(d.overallAbsent), pct=total?Number(d.overallPresent)*100/total:0;$('#donut').style.background=`conic-gradient(var(--navy) ${pct}%, #dceafb ${pct}% 100%)`;
    $('#navStudentCount').textContent=d.totalStudents;state.reports=r;renderLow(r);renderRecent(h.slice(0,5));
  }catch(e){showToast(e.message,true);}
}
function renderRecent(rows){const body=$('#recentRows');body.innerHTML=rows.map(a=>`<tr><td><div class="student-cell"><span class="row-avatar">${esc(initials(a.studentName))}</span><b>${esc(a.studentName)}</b></div></td><td>${esc(a.usn)}</td><td>${prettyDate(a.date)}</td><td>${statusPill(a.present)}</td></tr>`).join('');$('#recentEmpty').classList.toggle('hidden',rows.length>0);}
function renderLow(reports){const rows=reports.filter(r=>r.low).slice(0,3);$('#lowCount').textContent=reports.filter(r=>r.low).length;$('#lowList').innerHTML=rows.length?rows.map(r=>`<div class="low-person"><span class="person-avatar">${esc(initials(r.name))}</span><span class="low-name">${esc(r.name)}<small class="low-usn">${esc(r.usn)}</small></span><span class="low-percent">${Number(r.percentage).toFixed(1)}%</span></div>`).join(''):'<div class="empty-note">No attendance concerns right now.</div>';}
function statusPill(present){return `<span class="status-pill ${present?'status-present':'status-absent'}">${present?'Present':'Absent'}</span>`;}

async function loadStudents(query=$('#studentSearch').value){
  try{state.students=await api(`/api/students?search=${encodeURIComponent(query)}`);$('#studentTotal').textContent=state.students.length;$('#navStudentCount').textContent=state.students.length;
    $('#studentRows').innerHTML=state.students.map(s=>`<tr><td><div class="student-cell"><span class="row-avatar">${esc(initials(s.name))}</span><div><b>${esc(s.name)}</b><small>${esc(s.role||'Student')}</small></div></div></td><td>${esc(s.usn)}</td><td>${esc(s.branch)}</td><td>${s.semester}</td><td><div class="action-group"><button class="table-action" data-edit="${s.id}">Edit</button><button class="table-action delete" data-delete="${s.id}">Delete</button></div></td></tr>`).join('');
    $('#studentsEmpty').classList.toggle('hidden',state.students.length>0);
  }catch(e){showToast(e.message,true);}
}
$('#studentSearch').addEventListener('input',debounce(e=>loadStudents(e.target.value),220));
function openStudent(student){const form=$('#studentForm');form.reset();form.elements.id.value=student?.id||'';$('#dialogTitle').textContent=student?'Edit student':'Add student';$('#submitStudent').textContent=student?'Save changes':'Save student';if(student){form.elements.name.value=student.name;form.elements.usn.value=student.usn;form.elements.branch.value=student.branch;form.elements.semester.value=student.semester;}$('#studentDialog').showModal();}
$('#addStudent').addEventListener('click',()=>openStudent());
$('#closeDialog').addEventListener('click',()=>$('#studentDialog').close());$('#cancelDialog').addEventListener('click',()=>$('#studentDialog').close());
$('#studentRows').addEventListener('click',async e=>{const edit=e.target.closest('[data-edit]'),del=e.target.closest('[data-delete]');if(edit){const student=state.students.find(s=>String(s.id)===edit.dataset.edit);if(student)openStudent(student);}if(del){const student=state.students.find(s=>String(s.id)===del.dataset.delete);if(!student)return;if(confirm(`Delete ${student.name}? Their attendance records will also be removed.`)){try{await api(`/api/students/${student.id}`,{method:'DELETE'});showToast('Student deleted.');await loadStudents();await loadDashboard();}catch(err){showToast(err.message,true);}}}});
$('#studentForm').addEventListener('submit',async e=>{e.preventDefault();const f=new FormData(e.target);const values=Object.fromEntries(f.entries());const id=values.id;delete values.id;try{await api(id?`/api/students/${id}`:'/api/students',{method:id?'PUT':'POST',body:params(values)});$('#studentDialog').close();showToast(id?'Student details updated.':'Student added to your class.');await loadStudents();await loadDashboard();}catch(err){showToast(err.message,true);}});

async function loadMarking(){
  try{state.students=await api('/api/students');const date=$('#markDate').value||today;const records=await api(`/api/attendance/date?date=${encodeURIComponent(date)}`);const marked=new Map(records.map(a=>[Number(a.studentId),a]));state.selected.clear();
    $('#markTotal').textContent=state.students.length;$('#markRows').innerHTML=state.students.map(s=>{const existing=marked.get(Number(s.id));const selected=existing?Boolean(existing.present):true;state.selected.set(Number(s.id),selected);return `<tr data-student="${s.id}"><td><div class="student-cell"><span class="row-avatar">${esc(initials(s.name))}</span><div><b>${esc(s.name)}</b><small>${esc(s.branch)} · Semester ${s.semester}</small></div></div></td><td>${esc(s.usn)}</td><td>${esc(s.branch)}</td><td>${s.semester}</td><td>${existing?statusPill(existing.present):`<div class="mark-select"><button class="mark-choice ${selected?'selected present':''}" data-status="present">✓ Present</button><button class="mark-choice ${!selected?'selected absent':''}" data-status="absent">− Absent</button></div>`}</td></tr>`;}).join('');
    $('#markEmpty').classList.toggle('hidden',state.students.length>0);$('#alreadySaved').classList.toggle('hidden',records.length===0);const save=$('#saveAttendance');save.disabled=state.students.length===0||records.length===state.students.length;save.textContent=records.length===state.students.length&&state.students.length?'Attendance saved ✓':'Save attendance →';
  }catch(e){showToast(e.message,true);}
}
$('#markDate').addEventListener('change',loadMarking);
$('#markRows').addEventListener('click',e=>{const b=e.target.closest('[data-status]');if(!b)return;const tr=b.closest('[data-student]');const id=Number(tr.dataset.student);const present=b.dataset.status==='present';state.selected.set(id,present);tr.querySelectorAll('.mark-choice').forEach(x=>x.classList.remove('selected','present','absent'));b.classList.add('selected',present?'present':'absent');});
$('#allPresent').addEventListener('click',()=>{$$('#markRows tr').forEach(tr=>{const b=tr.querySelector('[data-status="present"]');if(b)b.click();});});
$('#saveAttendance').addEventListener('click',async()=>{const date=$('#markDate').value;if(!date){showToast('Choose a class date first.',true);return;}const records=await api(`/api/attendance/date?date=${encodeURIComponent(date)}`);const existing=new Set(records.map(a=>Number(a.studentId)));const pending=state.students.filter(s=>!existing.has(Number(s.id)));if(!pending.length){showToast('Attendance is already saved for this date.',true);return;}const button=$('#saveAttendance');button.disabled=true;try{for(const s of pending){await api('/api/attendance',{method:'POST',body:params({studentId:s.id,date,status:state.selected.get(Number(s.id))?'PRESENT':'ABSENT'})});}showToast(`Attendance saved for ${pending.length} student${pending.length===1?'':'s'}.`);await loadMarking();await loadDashboard();}catch(e){showToast(e.message,true);await loadMarking();}finally{button.disabled=false;}});

async function loadHistory(query=$('#historySearch').value){try{state.attendance=await api(`/api/attendance?search=${encodeURIComponent(query)}`);$('#historyTotal').textContent=state.attendance.length;$('#historyRows').innerHTML=state.attendance.map(a=>`<tr><td><div class="student-cell"><span class="row-avatar">${esc(initials(a.studentName))}</span><b>${esc(a.studentName)}</b></div></td><td>${esc(a.usn)}</td><td>${prettyDate(a.date)}</td><td>${statusPill(a.present)}</td></tr>`).join('');$('#historyEmpty').classList.toggle('hidden',state.attendance.length>0);}catch(e){showToast(e.message,true);}}
$('#historySearch').addEventListener('input',debounce(e=>loadHistory(e.target.value),220));
async function loadReports(query=$('#reportSearch').value){try{state.reports=await api('/api/reports');const q=query.trim().toLowerCase();const rows=state.reports.filter(r=>!q||r.name.toLowerCase().includes(q)||r.usn.toLowerCase().includes(q));$('#reportTotal').textContent=rows.length;$('#reportRows').innerHTML=rows.map(r=>`<tr><td><div class="student-cell"><span class="row-avatar">${esc(initials(r.name))}</span><div><b>${esc(r.name)}</b><small>${esc(r.branch)} · Sem ${r.semester}</small></div></div></td><td>${esc(r.usn)}</td><td>${r.attended}</td><td>${r.total}</td><td><span class="attendance-meter"><i class="${r.low?'low':''}" style="width:${Math.min(100,Number(r.percentage))}%"></i></span><span class="report-pct ${r.low?'low':''}">${Number(r.percentage).toFixed(1)}%</span></td><td><span class="report-status ${r.low?'low':''}">${r.total===0?'No classes yet':r.low?'Below 75%':'On track'}</span></td></tr>`).join('');$('#reportsEmpty').classList.toggle('hidden',rows.length>0);}catch(e){showToast(e.message,true);}}
$('#reportSearch').addEventListener('input',debounce(e=>loadReports(e.target.value),220));
function debounce(fn,wait){let timer;return(...args)=>{clearTimeout(timer);timer=setTimeout(()=>fn(...args),wait);};}

loadStatus();loadDashboard();
