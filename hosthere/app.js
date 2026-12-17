const API_URL = window.HOSTHERE_API_URL || "/api/chat";
const messagesEl = document.querySelector("#messages");
const form = document.querySelector("#composer");
const promptEl = document.querySelector("#prompt");
const sendButton = document.querySelector("#send");
const typing = document.querySelector("#typing");
const fileInput = document.querySelector("#file-input");
const attachmentsEl = document.querySelector("#attachments");
const charCount = document.querySelector("#char-count");
let history = [];
let attachments = [];

function escapeHtml(value){return value.replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));}
function formatText(value){
  const safe=escapeHtml(value);
  return safe.split(/```([\s\S]*?)```/g).map((part,i)=>i%2?'<pre><code>'+part.replace(/^w+\n/,'')+'</code></pre>':part.split(/\n{2,}/).map(p=>'<p>'+p.replace(/\n/g,"<br>").replace(/\*\*(.*?)\*\*/g,"<strong>$1</strong>").replace(/`([^`]+)`/g,"<code>$1</code>")+'</p>').join("")).join("");
}
function addMessage(role,content,html){
  const item=document.createElement("article");
  item.className="message "+role;
  const bubble=document.createElement("div");
  bubble.className="bubble";
  bubble.innerHTML=html||formatText(content);
  if(role==="assistant"){
    const avatar=document.createElement("div");avatar.className="avatar";avatar.textContent="✳";
    item.append(avatar,bubble);
  }else item.append(bubble);
  messagesEl.append(item);
  messagesEl.scrollIntoView({behavior:"smooth",block:"end"});
  return bubble;
}
function showIntro(show){document.querySelector("#intro").classList.toggle("hidden",!show);}
function setBusy(value){sendButton.disabled=value;typing.classList.toggle("hidden",!value);}
function resizeInput(){promptEl.style.height="auto";promptEl.style.height=Math.min(promptEl.scrollHeight,180)+"px";charCount.textContent=promptEl.value.length.toLocaleString("pt-BR")+" / 12.000";}
function renderAttachments(){
  attachmentsEl.innerHTML="";
  attachments.forEach((file,index)=>{
    const chip=document.createElement("span");chip.className="attachment-chip";
    chip.textContent=file.name;
    const remove=document.createElement("button");remove.type="button";remove.textContent="×";remove.setAttribute("aria-label","Remover "+file.name);
    remove.onclick=()=>{attachments.splice(index,1);renderAttachments();};
    chip.append(remove);attachmentsEl.append(chip);
  });
}
async function readFile(file){
  const max=500000;
  if(file.size>max) throw new Error(file.name+" ultrapassa 500 KB.");
  if(file.type.startsWith("image/")){
    return new Promise((resolve,reject)=>{const reader=new FileReader();reader.onload=()=>resolve({name:file.name,type:"image",data:reader.result});reader.onerror=reject;reader.readAsDataURL(file);});
  }
  const text=await file.text();
  if(!/\.(txt|md|json|csv|html|css|js|xml|svg)$/i.test(file.name)) throw new Error("Formato não suportado para leitura: "+file.name);
  return {name:file.name,type:"text",data:text.slice(0,50000)};
}
fileInput.addEventListener("change",async()=>{
  for(const file of Array.from(fileInput.files||[])){
    try{attachments.push(await readFile(file));}
    catch(error){addMessage("assistant",error.message);}
  }
  fileInput.value="";renderAttachments();
});
promptEl.addEventListener("input",resizeInput);
document.querySelectorAll(".suggestion").forEach(button=>button.addEventListener("click",()=>{promptEl.value=button.dataset.prompt;resizeInput();promptEl.focus();}));
document.querySelector("#new-chat").addEventListener("click",()=>{history=[];messagesEl.innerHTML="";attachments=[];renderAttachments();showIntro(true);promptEl.value="";resizeInput();});
function addPreviewIfHtml(bubble,answer){
  const match=answer.match(/```(?:html)?\s*([\s\S]*?)```/i);
  if(!match || !/<(html|!doctype|body|main|section)/i.test(match[1])) return;
  const actions=document.createElement("div");actions.className="message-actions";
  const preview=document.createElement("button");preview.className="mini-action";preview.textContent="Abrir prévia";
  const download=document.createElement("button");download.className="mini-action";download.textContent="Baixar HTML";
  preview.onclick=()=>{
    const frame=document.createElement("iframe");frame.className="site-preview";frame.title="Prévia do site gerado";frame.setAttribute("sandbox","allow-scripts");frame.srcdoc=match[1];
    const old=bubble.querySelector("iframe");if(old)old.remove();bubble.append(frame);
  };
  download.onclick=()=>{
    const blob=new Blob([match[1]],{type:"text/html;charset=utf-8"});const url=URL.createObjectURL(blob);
    const a=document.createElement("a");a.href=url;a.download="site-hosthere.html";a.click();URL.revokeObjectURL(url);
  };
  actions.append(preview,download);bubble.append(actions);
}
form.addEventListener("submit",async event=>{
  event.preventDefault();
  const text=promptEl.value.trim();
  if(!text && !attachments.length) return;
  if(text.length>12000)return;
  showIntro(false);
  const fileContext=attachments.map(file=>file.type==="text"?"\n\n[Arquivo: "+file.name+"]\n"+file.data:"").join("");
  const imageParts=attachments.filter(file=>file.type==="image").map(file=>({type:"image_url",image_url:{url:file.data}}));
  const userContent=text+fileContext;
  addMessage("user",text+(attachments.length?"\n\n📎 "+attachments.map(f=>f.name).join(", "):""));
  history.push({role:"user",content:imageParts.length?[{type:"text",text:userContent},...imageParts]:userContent});
  promptEl.value="";resizeInput();attachments=[];renderAttachments();setBusy(true);
  try{
    const response=await fetch(API_URL,{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({messages:history})});
    const data=await response.json();
    if(!response.ok)throw new Error(data.error||"Falha ao consultar a IA ("+response.status+").");
    const answer=data.reply||"A IA retornou uma resposta vazia.";
    history.push({role:"assistant",content:answer});
    const bubble=addMessage("assistant",answer);
    addPreviewIfHtml(bubble,answer);
  }catch(error){
    history.pop();
    addMessage("assistant","Não foi possível concluir a solicitação. "+error.message+"\n\nConfira se a API está configurada e tente novamente.");
  }finally{setBusy(false);promptEl.focus();}
});
resizeInput();