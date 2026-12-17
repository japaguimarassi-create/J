(function(){
"use strict";
const REPO="japaguimarassi-create/J",BRANCH="morse-256-training",API="https://api.github.com/repos/"+REPO;
const $=id=>document.getElementById(id);
let runs=[],jobs=[],stage2Jobs=[],artifacts=[],metrics=[],stage2Status=null,refreshing=false,lastRefresh=0;
const pages={overview:"Visão geral",runs:"Execuções",curriculum:"Currículo avançado",metrics:"Métricas",architecture:"Arquitetura",artifacts:"Checkpoints e arquivos"};
const domains=["Matemática pura","Teoria dos números","Álgebra abstrata","Cálculo","Álgebra linear","Combinatória","Probabilidade","Estatística","Geometria","Pesquisa operacional","Mecânica clássica","Sistemas de energia","Termodinâmica","Engenharia elétrica","Mecânica dos fluidos","Ciência dos materiais","Processamento de sinais","Engenharia de controle","Mecânica quântica","Química analítica","Biologia molecular","Epidemiologia","Teoria dos grafos","Programação dinâmica","Algoritmos de strings","Engenharia de bancos de dados","Python","C++17","Java 21","Depuração de software","Redes de computadores","Sistemas operacionais","Construção de compiladores","Teoria da informação","Lógica formal","Microeconomia","Matemática financeira","Gerenciamento de projetos","Arquitetura de computadores","Engenharia estrutural","Geofísica","Astronomia","Teoria musical","Arte digital","Sistemas distribuídos","Criptografia clássica","Métricas de machine learning","Robótica","Método histórico","Raciocínio jurídico formal","Linguística","Análise literária","Ecologia","Ciência agrícola","Psicometria","Pesquisa em educação","Cibersegurança defensiva","Sistemas de comunicação","Manufatura","Geografia","Raciocínio ético","Bioquímica","Estruturas de dados","Sistemas de transporte"];
function fmtDate(s){if(!s)return"—";const d=new Date(s);return isNaN(d)?"—":d.toLocaleString("pt-BR",{day:"2-digit",month:"2-digit",hour:"2-digit",minute:"2-digit"})}
function fmtDur(seconds){if(!Number.isFinite(seconds)||seconds<0)return"—";const s=Math.floor(seconds),h=Math.floor(s/3600),m=Math.floor(s%3600/60),r=s%60;return h?String(h)+"h "+String(m).padStart(2,"0")+"m":m?String(m)+"m "+String(r).padStart(2,"0")+"s":r+"s"}
function fmtBytes(n){if(!Number.isFinite(n))return"—";return n>=1048576?(n/1048576).toFixed(1)+" MB":(n/1024).toFixed(0)+" KB"}
function stateLabel(s,c){if(s==="in_progress"||s==="queued"||s==="waiting"||s==="pending")return s==="in_progress"?"Em execução":s==="queued"?"Na fila":"Aguardando";if(c==="success")return"Sucesso";if(c==="failure")return"Falhou";if(c==="cancelled")return"Cancelado";if(c==="timed_out")return"Tempo esgotado";if(c==="action_required")return"Ação necessária";return c||s||"Desconhecido"}
function stateClass(s,c){if(s==="in_progress"||s==="queued"||s==="waiting"||s==="pending")return"running";if(c==="success")return"success";if(c==="failure"||c==="timed_out")return"failure";return""}
function runType(r){const path=r.path||"";if(path.includes("morse256-training.yml"))return"principal";if(path.includes("morse256-stage2.yml")||/stage.?2/i.test(r.name||""))return"stage2";if(path.includes("morse256-advanced-checks.yml"))return"checks";return"other"}
async function api(path){const r=await fetch(API+path,{headers:{"Accept":"application/vnd.github+json","X-GitHub-Api-Version":"2022-11-28"}});if(!r.ok){let msg="HTTP "+r.status;try{const d=await r.json();msg=d.message||msg}catch(e){}throw new Error(msg)}return r.json()}
function showPage(name){document.querySelectorAll(".page").forEach(p=>p.classList.toggle("active",p.id==="page-"+name));document.querySelectorAll(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.page===name));$("pageTitle").textContent=pages[name]||"MORSE-256";if(name==="runs")drawRuns();if(name==="artifacts")drawArtifacts();if(name==="metrics")drawMetrics()}
function setApi(ok,msg){$("apiDot").style.background=ok?"var(--green)":"var(--red)";$("apiText").textContent=msg;$("apiText").parentElement.classList.toggle("ok",ok)}
function latest(type){
 const matches=runs.filter(r=>runType(r)===type);
 return matches.find(r=>r.status==="in_progress")||matches.find(r=>["queued","waiting","pending"].includes(r.status))||matches[0]||null;
}
function elapsedRun(r){if(!r)return null;const start=r.run_started_at||r.created_at;const end=r.status==="completed"?(r.updated_at||new Date().toISOString()):new Date().toISOString();return Math.max(0,(new Date(end)-new Date(start))/1000)}
function setText(id,value){$(id).textContent=value}
function renderState(){
 const main=latest("principal"),stage2=latest("stage2");
 if(!main){
  setText("globalStatus","Sem execução principal");setText("globalStatusSub","Nenhum run encontrado na branch MORSE-256");
  $("globalPulse").className="pulse";setText("mainRunState","—");setText("mainRunMeta","Nenhum run detectado");
  setText("currentStep","—");setText("currentStepMeta","Sem jobs");setText("elapsed","—");setText("runNumber","RUN —");
  $("pipeline").innerHTML='<div class="empty">Nenhuma execução principal encontrada.</div>';
 }else{
  const label=stateLabel(main.status,main.conclusion),active=main.status==="in_progress"||main.status==="queued";
  setText("globalStatus",label);setText("globalStatusSub","MORSE-256 Training · #"+main.run_number);
  $("globalPulse").className="pulse "+(active?"running":main.conclusion==="success"?"success":main.conclusion==="failure"?"failure":"");
  setText("mainRunState",label);setText("mainRunMeta","#"+main.run_number+" · "+fmtDate(main.created_at));
  setText("elapsed",fmtDur(elapsedRun(main)));setText("elapsedMeta",main.status==="completed"?"Sessão encerrada":"Tempo desde o início do run");
  setText("runNumber","RUN #"+main.run_number);$("mainRunLink").href=main.html_url;
  drawPipeline(jobs,"pipeline");
  const job=jobs[0],steps=job&&job.steps||[],current=steps.find(x=>x.status==="in_progress")||steps[steps.length-1];
  setText("currentStep",current?current.name:"Aguardando job");
  setText("currentStepMeta",current?stateLabel(current.status,current.conclusion)+" · "+fmtDate(current.started_at):"Jobs ainda não iniciados");
 }
 if(stage2){
  const label=stateLabel(stage2.status,stage2.conclusion),job=stage2Jobs[0],steps=job&&job.steps||[];
  const current=steps.find(x=>x.status==="in_progress")||steps[steps.length-1];
  $("stage2State").textContent=label.toUpperCase();
  $("stage2RunDetail").textContent="Run #"+stage2.run_number+" · "+fmtDate(stage2.created_at)+" · "+fmtDur(elapsedRun(stage2))+(current?" · Etapa: "+current.name:"")+".";
  $("stage2RunLink").href=stage2.html_url;
  drawPipeline(stage2Jobs,"stage2Pipeline");
 }else{
  $("stage2State").textContent="NÃO INICIADO";
  $("stage2RunDetail").textContent="Nenhuma execução MORSE-256 Stage 2 encontrada na main.";
  $("stage2RunLink").href="https://github.com/"+REPO+"/actions/workflows/morse256-stage2.yml";
  $("stage2Pipeline").innerHTML='<div class="empty">A etapa avançada ainda não foi iniciada.</div>';
 }
 const latestSteps=jobs.reduce((n,j)=>n+(j.steps||[]).filter(x=>x.status==="completed").length,0);
 setText("runnerLabel",jobs.length?jobs.length+" job(s) · "+latestSteps+" etapas concluídas":"GitHub-hosted runner");
 setText("artifactCount",String(artifacts.length));setText("artifactMeta",artifacts.length?"Artefatos MORSE encontrados":"Sem artefatos detectados");
 setText("updatedAt","Atualizado "+new Date().toLocaleTimeString("pt-BR",{hour:"2-digit",minute:"2-digit",second:"2-digit"}));
}
function drawPipeline(jobList,targetId){
 const p=$(targetId||"pipeline");p.textContent="";
 const stepList=(jobList[0]&&jobList[0].steps)||[];
 if(!stepList.length){p.innerHTML='<div class="empty">Detalhes de etapa ainda não disponíveis.</div>';return}
 stepList.forEach(step=>{
  const row=document.createElement("div"),icon=document.createElement("span"),name=document.createElement("span"),dur=document.createElement("span");
  row.className="pipeline-row";icon.className="step-icon "+(step.status==="in_progress"?"in_progress":step.conclusion==="success"?"success":step.conclusion==="failure"?"failure":"");icon.textContent=step.conclusion==="success"?"✓":step.status==="in_progress"?"●":step.conclusion==="failure"?"!":"·";
  name.className="step-name";name.textContent=step.name;dur.className="step-time";
  const seconds=step.started_at?((new Date(step.completed_at||Date.now())-new Date(step.started_at))/1000):0;
  dur.textContent=step.status==="in_progress"?"ATIVO · "+fmtDur(seconds):step.completed_at?fmtDur(seconds):stateLabel(step.status,step.conclusion);
  row.append(icon,name,dur);p.append(row);
 });
}
function drawRuns(){
 const root=$("runTable");if(!runs.length){root.innerHTML='<div class="empty">Nenhuma execução encontrada.</div>';return}
 root.innerHTML='<div class="run-row header"><span>EXECUÇÃO</span><span>WORKFLOW</span><span>ESTADO</span><span>INÍCIO</span><span>RUN</span></div>';
 runs.filter(r=>runType(r)!=="other").forEach(r=>{
  const row=document.createElement("div");row.className="run-row";
  const name=document.createElement("div");name.className="run-name";const a=document.createElement("a");a.href=r.html_url;a.target="_blank";a.rel="noreferrer";a.textContent=r.display_title||r.name;a.style.fontWeight="750";const sub=document.createElement("small");sub.textContent=(r.event||"event")+" · "+String(r.head_sha||"").slice(0,8);name.append(a,sub);
  const workflow=document.createElement("span");workflow.textContent=r.name;
  const state=document.createElement("span");state.className="run-state";const dot=document.createElement("i");dot.className="state-dot "+stateClass(r.status,r.conclusion);state.append(dot,document.createTextNode(stateLabel(r.status,r.conclusion)));
  const started=document.createElement("span");started.textContent=fmtDate(r.run_started_at||r.created_at);
  const run=document.createElement("span");run.textContent="#"+r.run_number+" · "+fmtDur(elapsedRun(r));
  row.append(name,workflow,state,started,run);root.append(row);
 });
}
function drawRecent(){
 const root=$("recentActivity");root.textContent="";const filtered=runs.filter(r=>runType(r)!=="other").slice(0,5);
 if(!filtered.length){root.innerHTML='<div class="empty">Nenhuma execução ainda.</div>';return}
 filtered.forEach(r=>{const row=document.createElement("div"),left=document.createElement("div"),b=document.createElement("b"),small=document.createElement("small"),badge=document.createElement("span");row.className="activity";left.className="activity-main";b.textContent=r.name+" · #"+r.run_number;small.textContent=fmtDate(r.created_at)+" · "+fmtDur(elapsedRun(r));badge.className="badge "+stateClass(r.status,r.conclusion);badge.textContent=stateLabel(r.status,r.conclusion);left.append(b,small);row.append(left,badge);root.append(row)});
}
function setRoundProgress(status){
 const rounds=Number(status.completed_rounds||0),cursor=Number(status.cursor_in_current_epoch||0),per=Number(status.questions_per_epoch||5000),totalRounds=Number(status.total_rounds||250),presentations=Number(status.presentations_completed||rounds*per+cursor),max=totalRounds*per;
 const pct=Math.max(0,Math.min(100,rounds/totalRounds*100));
 setText("roundProgress",rounds.toLocaleString("pt-BR"));$("roundBar").style.width=pct+"%";
 setText("curriculumRounds",rounds.toLocaleString("pt-BR"));$("curriculumBar").style.width=pct+"%";
 setText("presentations",presentations.toLocaleString("pt-BR"));setText("curriculumPresentations",presentations.toLocaleString("pt-BR"));
 $("presentationsBar").style.width=Math.min(100,presentations/max*100)+"%";
 setText("advancedTag",status.complete?"CONCLUÍDO":"STATUS IMPORTADO");
 setText("curriculumDetail","Rodada "+Math.min(rounds+1,totalRounds)+" · cursor "+cursor.toLocaleString("pt-BR")+" / "+per.toLocaleString("pt-BR")+" · "+Number(status.optimizer_steps||0).toLocaleString("pt-BR")+" passos do otimizador.");
 setText("curriculumNote",status.complete?"Relatório stage2_status.json indica 250 rodadas completas.":"Progresso apresentado a partir do arquivo de status importado.");
}
function drawDomains(){const root=$("domainGrid");root.textContent="";domains.forEach(d=>{const s=document.createElement("span");s.className="domain";s.textContent=d;root.append(s)})}
function renderMetricStats(){
 const last=metrics.length?metrics[metrics.length-1]:null;
 const loss=last&&Number.isFinite(Number(last.validation_loss))?Number(last.validation_loss):null;
 const acc=last&&Number.isFinite(Number(last.validation_token_accuracy))?Number(last.validation_token_accuracy):null;
 const reward=last&&Number.isFinite(Number(last.reward))?Number(last.reward):null;
 setText("metricStep",last&&last.step!==undefined?Number(last.step).toLocaleString("pt-BR"):"—");
 setText("metricLoss",loss===null?"—":loss.toFixed(5));setText("metricAccuracy",acc===null?"—":(acc*100).toFixed(2)+"%");
 setText("metricReward",reward===null?"—":reward.toFixed(4));
 setText("overviewLoss",loss===null?"—":loss.toFixed(4));setText("overviewAccuracy",acc===null?"—":(acc*100).toFixed(1)+"%");setText("overviewReward",reward===null?"—":reward.toFixed(3));
 setText("metricsSource",metrics.length?metrics.length+" linhas de métricas carregadas no navegador. Último step: "+(last.step??"—")+".":"Nenhum arquivo importado. Baixe os artefatos do run e selecione metrics.jsonl ou stage2_metrics.jsonl.");
}
function svgChart(target,field,colorClass){
 const root=$(target),data=metrics.filter(m=>Number.isFinite(Number(m[field]))).slice(-250);
 if(!data.length){root.innerHTML='<div class="empty">Sem dados para '+field+'. Importe um arquivo de métricas JSONL.</div>';return}
 const vals=data.map(x=>Number(x[field]));let min=Math.min(...vals),max=Math.max(...vals);if(min===max){min-=.05;max+=.05}
 const W=700,H=245,L=48,R=18,T=18,B=33,iw=W-L-R,ih=H-T-B;
 const x=i=>L+(data.length===1?iw/2:i/(data.length-1)*iw),y=v=>T+(max-v)/(max-min)*ih;
 let html='<svg viewBox="0 0 '+W+' '+H+'" role="img" aria-label="Gráfico de '+field+'">';
 for(let i=0;i<4;i++){const yy=T+i*ih/3;const label=(max-(max-min)*i/3).toFixed(3);html+='<line class="chart-grid" x1="'+L+'" y1="'+yy+'" x2="'+(W-R)+'" y2="'+yy+'"/><text class="chart-label" x="'+(L-7)+'" y="'+(yy+3)+'" text-anchor="end">'+label+'</text>'}
 const pts=vals.map((v,i)=>x(i)+","+y(v)).join(" ");html+='<polyline class="chart-line '+(colorClass||"")+'" points="'+pts+'"/>';
 [0,Math.floor((data.length-1)/2),data.length-1].filter((v,i,a)=>a.indexOf(v)===i).forEach(i=>{html+='<circle class="chart-dot" cx="'+x(i)+'" cy="'+y(vals[i])+'" r="3.2"/>'});
 const first=data[0].step??data[0].round??0,last=data[data.length-1].step??data[data.length-1].round??data.length;html+='<text class="chart-label" x="'+L+'" y="'+(H-8)+'">Início: '+first+'</text><text class="chart-label" x="'+(W-R)+'" y="'+(H-8)+'" text-anchor="end">Último: '+last+'</text></svg>';
 root.innerHTML=html;
}
function drawMetrics(){
 renderMetricStats();
 svgChart("lossChart","validation_loss","");
 svgChart("accuracyChart",metrics.some(m=>Number.isFinite(Number(m.validation_token_accuracy)))?"validation_token_accuracy":"reward","alt");
 svgChart("overviewChart",metrics.some(m=>Number.isFinite(Number(m.validation_loss)))?"validation_loss":"reward","");
 const losses=metrics.map(x=>Number(x.validation_loss)).filter(Number.isFinite);
 setText("lossRange",losses.length?Math.min(...losses).toFixed(4)+" → "+Math.max(...losses).toFixed(4):"SEM DADOS");
 setText("accuracyRange",metrics.length?"REGISTROS: "+metrics.length:"SEM DADOS");
}
async function readMetrics(file){
 const text=await file.text();let rows=[];
 if(file.name.toLowerCase().endsWith(".json")){const v=JSON.parse(text);if(Array.isArray(v))rows=v;else if(Array.isArray(v.metrics))rows=v.metrics;else if(v.stage==="advanced-5000x25"||v.complete!==undefined){stage2Status=v;localStorage.setItem("morse256.stage2",JSON.stringify(v));setRoundProgress(v);toast("Status de treinamento avançado importado.");return}}
 else{text.split(/\r?\n/).forEach(line=>{if(!line.trim())return;try{rows.push(JSON.parse(line))}catch(e){}})}
 rows=rows.filter(x=>x&&typeof x==="object"&&(x.step!==undefined||x.validation_loss!==undefined));
 if(!rows.length)throw new Error("Nenhum registro de métrica reconhecido nesse arquivo.");
 metrics=rows.slice(-5000);try{localStorage.setItem("morse256.metrics",JSON.stringify(metrics))}catch(e){}
 drawMetrics();toast(metrics.length+" registros de métricas importados.");
}
function drawArtifacts(){
 const root=$("artifactList");root.textContent="";setText("artifactTotal",artifacts.length+" arquivo(s)");
 if(!artifacts.length){root.innerHTML='<div class="empty">Nenhum artefato MORSE encontrado nas últimas consultas.</div>';return}
 artifacts.slice(0,30).forEach(a=>{
  const row=document.createElement("div"),info=document.createElement("div"),b=document.createElement("b"),sm=document.createElement("small"),sz=document.createElement("span"),link=document.createElement("a");
  row.className="artifact";info.append(b,sm);b.textContent=a.name;sm.textContent="Criado "+fmtDate(a.created_at)+" · expira "+fmtDate(a.expires_at);
  sz.className="artifact-size";sz.textContent=fmtBytes(a.size_in_bytes);
  link.className="button button-outline";link.href="https://github.com/"+REPO+"/actions/runs/"+(a.workflow_run&&a.workflow_run.id||"")+"#artifacts";link.target="_blank";link.rel="noreferrer";link.textContent="Baixar ↗";
  row.append(info,sz,link);root.append(row);
 });
}
function getProgressFromJob(){
 const job=jobs[0];if(!job)return;
 const match=(job.steps||[]).find(s=>/train and resume/i.test(s.name));
 if(match){if(match.status==="in_progress"){setText("currentStepMeta","Etapa de treino ativa · ainda sem telemetria numérica");}else if(match.conclusion==="success"){setText("currentStepMeta","Treinamento encerrado nesta sessão");}}
}
async function refresh(){
 if(refreshing)return;refreshing=true;$("refreshBtn").disabled=true;setApi(false,"Atualizando…");
 try{
  const data=await api("/actions/runs?per_page=100");
  runs=(data.workflow_runs||[]).filter(r=>runType(r)!=="other"&&(r.head_branch===BRANCH||r.head_branch==="main")).sort((a,b)=>new Date(b.created_at)-new Date(a.created_at));
  const main=latest("principal"),stage2=latest("stage2");
  const requests=await Promise.all([
   main?api("/actions/runs/"+main.id+"/jobs?per_page=50"):Promise.resolve({jobs:[]}),
   stage2?api("/actions/runs/"+stage2.id+"/jobs?per_page=50"):Promise.resolve({jobs:[]}),
   api("/actions/artifacts?per_page=100")
  ]);
  jobs=requests[0].jobs||[];
  stage2Jobs=requests[1].jobs||[];
  const art=requests[2];
  artifacts=(art.artifacts||[]).filter(a=>/^morse256/i.test(a.name)&&!a.expired).sort((a,b)=>new Date(b.created_at)-new Date(a.created_at));
  setApi(true,"GitHub API conectada");setText("artifactCount",artifacts.length);renderState();drawRuns();drawRecent();drawArtifacts();getProgressFromJob();
  const advanced=latest("checks"),stage2Run=latest("stage2");
  if(stage2Run){setText("curriculumNote","Execução stage2 encontrada no GitHub Actions. Importe stage2_status.json para exibir o progresso exato.");}
  else if(advanced){setText("curriculumNote","Checks do benchmark avançado: "+stateLabel(advanced.status,advanced.conclusion)+". Isso valida o gerador de tarefas, não significa que as 250 rodadas foram treinadas.");}
  else{setText("curriculumNote","Nenhuma execução stage2 detectada. O benchmark pode existir sem que o treinamento avançado tenha sido iniciado.");}
  lastRefresh=Date.now();
 }catch(e){setApi(false,"GitHub indisponível: "+e.message);setText("updatedAt","Falha ao atualizar");if(!runs.length){setText("globalStatus","Sem conexão");setText("globalStatusSub",e.message)}}
 finally{$("refreshBtn").disabled=false;refreshing=false}
}
function wire(){
 document.querySelectorAll(".nav-item").forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.page)));
 document.querySelectorAll("[data-goto]").forEach(b=>b.addEventListener("click",()=>showPage(b.dataset.goto)));
 $("refreshBtn").onclick=refresh;$("runsRefresh").onclick=refresh;$("artifactRefresh").onclick=refresh;
 $("metricsFile").onchange=async e=>{const f=e.target.files&&e.target.files[0];if(f)try{await readMetrics(f)}catch(x){alert(x.message)}e.target.value=""};
 $("statusFile").onchange=async e=>{const f=e.target.files&&e.target.files[0];if(!f)return;try{const d=JSON.parse(await f.text());if(typeof d.completed_rounds!=="number")throw Error("Arquivo não parece ser stage2_status.json.");stage2Status=d;localStorage.setItem("morse256.stage2",JSON.stringify(d));setRoundProgress(d);toast("Status importado localmente.")}catch(x){alert(x.message)}e.target.value=""};
 $("clearMetrics").onclick=()=>{metrics=[];localStorage.removeItem("morse256.metrics");drawMetrics();toast("Métricas locais removidas.")};
 $("menuBtn").onclick=()=> $("sidebar").classList.toggle("expanded");
}
function init(){
 wire();drawDomains();
 try{const saved=JSON.parse(localStorage.getItem("morse256.metrics")||"[]");if(Array.isArray(saved))metrics=saved}catch(e){}
 try{const s=JSON.parse(localStorage.getItem("morse256.stage2")||"null");if(s){stage2Status=s;setRoundProgress(s)}}catch(e){}
 drawMetrics();refresh();
 setInterval(()=>{if(Date.now()-lastRefresh>360000)refresh();else if(latest("principal")&&latest("principal").status==="in_progress")renderState()},30000);
}
init();
if("serviceWorker" in navigator){window.addEventListener("load",()=>navigator.serviceWorker.register("./sw.js").catch(()=>{}))}
})();