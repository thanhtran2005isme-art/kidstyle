'use strict';
// Local-only regression runner. No credentials or OTPs written to repository, cloud or report.
const fs=require('node:fs'), path=require('node:path'), os=require('node:os'), crypto=require('node:crypto');
const {spawnSync}=require('node:child_process');
const base='http://localhost:5155';
const newman=require(process.env.KIDSTYLE_NEWMAN_MODULE||path.join(os.tmpdir(),'KidStyle-Newman','node_modules','newman'));
const mysql='C:/xampp/mysql/bin/mysql.exe',php='C:/xampp/php/php.exe';
const collection=JSON.parse(fs.readFileSync(path.join(__dirname,'KidStyle_API_Testing.postman_collection.json'),'utf8'));
const rid=crypto.randomBytes(4).toString('hex').toUpperCase(), lower=rid.toLowerCase();
const out=path.resolve(__dirname,'../../reports/postman',new Date().toISOString().replace(/[:.]/g,'-')+'_'+rid);
fs.mkdirSync(out,{recursive:true});
const secret=[];
const redact=s=>{let t=String(s||'');for(const v of secret)if(v)t=t.split(v).join('[redacted]');return t.replace(/eyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+/g,'[redacted JWT]').slice(0,600);};
function run(exe,args,input){const p=spawnSync(exe,args,{input,encoding:'utf8',windowsHide:true,timeout:30000,maxBuffer:4*1024*1024});if(p.status!==0)throw Error('Fixture process failed: '+redact((p.stderr||'').split(/\r?\n/).find(x=>x.includes('ERROR'))||p.error?.message||p.status));return p.stdout.trim();}
const sql=s=>run(mysql,['--no-defaults','--protocol=TCP','--host=127.0.0.1','--port=3306','--user=root','--default-character-set=utf8mb4','--batch','--skip-column-names','--raw','kidstyle'],s);
const q=v=>v==null?'NULL':"CONVERT(0x"+Buffer.from(String(v),'utf8').toString('hex')+" USING utf8mb4) COLLATE utf8mb4_unicode_ci";
const num=s=>{const n=Number(s);if(!Number.isSafeInteger(n)||n<1)throw Error('Expected positive fixture identifier');return n;};
const assert=(v,m)=>{if(!v)throw Error(m);};
function password(){const p='QA-Test!'+crypto.randomBytes(16).toString('hex');secret.push(p);return p;}
function phone(){for(let i=0;i<50;i++){const p='09'+String(crypto.randomInt(0,100000000)).padStart(8,'0');if(sql('SELECT COUNT(*) FROM NguoiDung WHERE SoDienThoai='+q(p))==='0')return p;}throw Error('No free QA phone');}
function hash(p){const h=run(php,[],"<?php echo password_hash(base64_decode('"+Buffer.from(p).toString('base64')+"'), PASSWORD_BCRYPT, array('cost'=>12));");assert(h.startsWith('$2'),'bcrypt setup failed');secret.push(h);return h;}
const accounts=[],products=[],orders=[];
const mkAccount=(suffix,staff=false)=>{
  const a={email:'qa-pm-'+lower+suffix+'@kidstyle.test',name:'Postman QA '+rid+suffix,password:password(),phone:phone(),staff};
  const h=hash(a.password);
  const s=staff
   ? "INSERT INTO NhanVien(Email,MatKhauHash,HoTen,VaiTroId,LaSuperAdmin,TrangThai,BiKhoa,GhiChu) SELECT "+q(a.email)+","+q(h)+","+q(a.name)+",Id,1,1,0,'QA Postman' FROM VaiTro WHERE MaVaiTro='admin'; SELECT LAST_INSERT_ID();"
   : "INSERT INTO NguoiDung(HoTen,Email,MatKhauHash,SoDienThoai,VaiTro,TrangThai,EmailDaXacThuc) VALUES("+[a.name,a.email,h,a.phone].map(q).join(',')+",'user',1,1); SELECT LAST_INSERT_ID();";
  a.id=num(sql(s));accounts.push(a);return a;
};
function mkProduct(suffix){
  const sku='QA-FX-PM-'+rid+'-'+suffix, name='QA PM '+rid+' '+suffix;
  const size='110',colors=['Trắng','Xanh dương'];
  const variant=colors.map((c,i)=>({Size:size,Color:c,Sku:sku+'-'+(i+1)}));
  const id=num(sql("START TRANSACTION; INSERT INTO SanPham(TenSanPham,DanhMucId,DanhMuc,DanhMucPhu,NhomTuoi,GioiTinh,Gia,TonKho,TrangThai,HinhAnh,DanhSachAnh,MoTaNgan,MoTaChiTiet,MaSanPham,Slug,Menu,DanhSachMau,DanhSachSize,BienThe) SELECT "+q(name)+",Id,'Bé trai',TenDanhMuc,'3-5 tuổi','Tre em',129000,12,'active','/images/qa/shirt.svg','[\"/images/qa/shirt.svg\"]','QA fixture','QA Postman fixture',"+q(sku)+","+q(sku.toLowerCase())+",'treem',"+q(JSON.stringify(colors))+","+q(JSON.stringify([size]))+","+q(JSON.stringify(variant))+" FROM DanhMuc WHERE Slug='ao-be-trai'; SET @p=LAST_INSERT_ID(); INSERT INTO TonKhoBienThe(SanPhamId,KichCo,MauSac,SoLuong,GiaVonTrungBinh) VALUES(@p,'110',"+q(colors[0])+",8,50000),(@p,'110',"+q(colors[1])+",4,50000); COMMIT; SELECT @p;"));
  const p={id,sku,variantId:num(sql("SELECT Id FROM TonKhoBienThe WHERE SanPhamId="+id+" AND KichCo='110' AND MauSac="+q(colors[0])))};
  products.push(p);return p;
}
async function http(method,route,body,token,expect){
  assert(route.startsWith('/api/')||route==='/health','Invalid local API route');
  const res=await fetch(base+route,{method,headers:{...(body?{'Content-Type':'application/json'}:{}),...(token?{Authorization:'Bearer '+token}:{})},...(body?{body:JSON.stringify(body)}:{}),signal:AbortSignal.timeout(25000)});
  if(expect!==undefined&&res.status!==expect)throw Error('QA setup '+method+' '+route+' expected '+expect+', got '+res.status);
  const data=await res.text();let json;try{json=JSON.parse(data)}catch{json=null;}
  return {status:res.status,json};
}
async function login(a){
  const body=a.staff?{email:a.email,password:a.password}:{identifier:a.email,password:a.password};
  const r=await http('POST',a.staff?'/api/auth/staff/login':'/api/auth/login',body,null,200);
  assert(r.json?.accessToken,'QA login response missing token');a.token=r.json.accessToken;secret.push(a.token,r.json.refreshToken||'');return a.token;
}
async function adminOrder(a,p){
  await http('POST','/api/cart',{productId:p.id,size:'110',color:'Trắng',quantity:1},a.token,200);
  const r=await http('POST','/api/orders',{customerName:a.name,customerPhone:a.phone,customerEmail:a.email,customerAddress:'QA nội bộ '+rid,paymentMethod:'COD',shippingProvider:'mock',shippingServiceCode:'standard',shippingFee:30000,note:'QA-PM-'+rid},a.token,201);
  assert(r.json?.status==='pending','QA order not pending');orders.push(r.json.id);return r.json.id;
}
async function mockOtp(a){
  await http('POST','/api/auth/otp/request',{identifier:a.email,channel:'email',purpose:'register'},null,200);
  for(let k=0;k<12;k++){
    const logs=fs.readdirSync(os.tmpdir(),{withFileTypes:true}).filter(d=>d.isDirectory()&&d.name.startsWith('KidStyle-')).map(d=>path.join(os.tmpdir(),d.name,'API.Auth.out.log')).filter(p=>fs.existsSync(p)).sort((a,b)=>fs.statSync(b).mtimeMs-fs.statSync(a).mtimeMs);
    for(const f of logs.slice(0,3)){
      const parts=fs.readFileSync(f,'utf8').split('====== EMAIL (mock) ======').filter(p=>p.split(/\r?\n/).some(l=>l.trim()==='To     : '+a.email));
      for(const p of parts.reverse()){const m=p.match(/>\s*([1-9][0-9]{5})\s*<\/div>/);if(m){secret.push(m[1]);return m[1];}}
    }
    await new Promise(r=>setTimeout(r,1000));
  }
  throw Error('Local mock OTP not found; registration suite cannot run');
}
function coupon(suffix,expired,used){
  sql("INSERT INTO MaGiamGia(MaCoupon,LoaiGiamGia,GiaTri,DonToiThieu,GiamToiDa,SoLuotDung,DaSuDung,NgayBatDau,NgayKetThuc,TrangThai,MoTa) VALUES("+q('QA-PM-'+rid+suffix)+",'percent',10,100000,50000,1,"+used+","+(expired?'UTC_TIMESTAMP()-INTERVAL 2 DAY,UTC_TIMESTAMP()-INTERVAL 1 DAY':'UTC_TIMESTAMP()-INTERVAL 1 DAY,UTC_TIMESTAMP()+INTERVAL 1 DAY')+",1,'QA Postman');");
}
function csv(s){return '"'+String(s??'').replace(/"/g,'""')+'"';}
function esc(s){return String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'})[c]);}
let admin,main,other,reg,product,adminProduct,baselineCoupon,dbChecks=[],rows=[],setupError=null,cleanupErrors=[];
const state={rid,accounts,products,orders};
function saveReport(){
  const totals={total:120,pass:rows.filter(r=>r.result==='PASS').length,fail:rows.filter(r=>r.result==='FAIL').length,error:rows.filter(r=>r.result==='ERROR').length,notRun:120-rows.filter(r=>['PASS','FAIL','ERROR'].includes(r.result)).length};
  const report={runId:rid,target:base,totals,setupError,dbChecks,cleanupErrors,cases:rows};
  fs.writeFileSync(path.join(out,'summary.json'),JSON.stringify(report,null,2));
  fs.writeFileSync(path.join(out,'summary.csv'),'\uFEFF'+['Test Case,Result,HTTP,Assertions,Failed Assertions,Message',...rows.map(r=>[r.name,r.result,r.http,r.assertions,r.failedAssertions,r.message].map(csv).join(','))].join('\r\n'));
  fs.writeFileSync(path.join(out,'index.html'),'<!doctype html><meta charset="utf-8"><title>KidStyle API QA</title><style>body{font:15px Segoe UI,Arial;margin:30px;color:#172033}table{border-collapse:collapse;width:100%}th,td{padding:8px;border-bottom:1px solid #ddd;text-align:left}th{background:#edf2f7}.PASS{color:#087b44}.FAIL,.ERROR{color:#b42318}</style><h1>KidStyle API QA — '+rid+'</h1><p>Local: '+base+'</p><p>'+esc(JSON.stringify(totals))+'</p><p>'+esc(setupError||'')+'</p><h2>Database checks</h2><pre>'+esc(JSON.stringify(dbChecks,null,2))+'</pre><h2>Cases</h2><table><thead><tr><th>Test case</th><th>Result</th><th>HTTP</th><th>Assertions</th><th>Message</th></tr></thead><tbody>'+rows.map(r=>'<tr><td>'+esc(r.name)+'</td><td class="'+r.result+'">'+r.result+'</td><td>'+esc(r.http)+'</td><td>'+r.assertions+'</td><td>'+esc(r.message)+'</td></tr>').join('')+'</tbody></table><h2>Cleanup</h2><pre>'+esc(JSON.stringify(cleanupErrors))+'</pre>');
  console.log('REPORT '+out);console.log('SUMMARY '+JSON.stringify(totals));console.log('DB_CHECKS '+JSON.stringify(dbChecks));if(setupError)console.log('SETUP_ERROR '+setupError);if(cleanupErrors.length)console.log('CLEANUP '+JSON.stringify(cleanupErrors));
  return totals;
}
async function cleanup(){
  if(!admin)return;
  // Cancel only orders owned by this run if still pending or confirmed.
  try{
    const pending=sql("SELECT Id FROM DonHang WHERE GhiChu="+q('QA-PM-'+rid)+" AND NguoiDungId IN ("+accounts.filter(a=>!a.staff).map(a=>a.id).join(',')+") AND TrangThai IN ('pending','confirmed');").split(/\r?\n/).filter(Boolean);
    for(const id of pending){try{await http('PUT','/api/admin/orders/'+num(id)+'/status',{trangThai:'cancelled'},admin.token,200);}catch(e){cleanupErrors.push(redact(e.message));}}
  }catch(e){cleanupErrors.push(redact(e.message));}
  for(const a of accounts.filter(a=>!a.staff)){
    try{
      const id=a.id;assert(sql("SELECT COUNT(*) FROM NguoiDung WHERE Id="+id+" AND Email="+q(a.email)+" AND VaiTro='user';")==='1','QA cleanup ownership check');
      sql("START TRANSACTION; UPDATE TonKhoBienThe v JOIN (SELECT SanPhamId,KichCo,MauSac,SUM(SoLuong) qty FROM GioHang WHERE NguoiDungId="+id+" AND GiuDenLuc IS NOT NULL GROUP BY SanPhamId,KichCo,MauSac) c ON v.SanPhamId=c.SanPhamId AND v.KichCo=c.KichCo AND v.MauSac=c.MauSac SET v.SoLuongDaGiu=GREATEST(0,v.SoLuongDaGiu-c.qty); DELETE FROM GioHang WHERE NguoiDungId="+id+"; UPDATE NguoiDung SET TrangThai=0,RefreshToken=NULL,RefreshTokenExpiry=NULL WHERE Id="+id+" AND Email="+q(a.email)+" AND VaiTro='user'; COMMIT;");
    }catch(e){cleanupErrors.push(redact(e.message));}
  }
  try{
    if(reg)sql("UPDATE NguoiDung SET TrangThai=0,RefreshToken=NULL,RefreshTokenExpiry=NULL WHERE Email="+q(reg.email)+" AND VaiTro='user';");
    for(const p of products)sql("UPDATE SanPham SET TrangThai='draft' WHERE Id="+p.id+" AND MaSanPham="+q(p.sku)+";");
    // In case an expected reject unexpectedly creates a product, isolate this run's uniquely named fixture.
    sql("UPDATE SanPham SET TrangThai='draft' WHERE MaSanPham LIKE "+q('QA-FX-PM-'+rid+'-%')+" OR Slug LIKE "+q('qa-pm-'+rid.toLowerCase()+'-%')+";");
    sql("DELETE FROM DanhMuc WHERE Slug="+q('qa-pm-'+rid+'-child')+" AND TenDanhMuc="+q('QA PM Child '+rid)+"; DELETE FROM DanhMuc WHERE Slug="+q('qa-pm-'+rid)+" AND TenDanhMuc IN ("+q('QA PM '+rid)+","+q('QA PM Edited '+rid)+") AND NOT EXISTS(SELECT 1 FROM SanPham WHERE DanhMucId=DanhMuc.Id) AND NOT EXISTS(SELECT 1 FROM (SELECT DanhMucChaId FROM DanhMuc) children WHERE children.DanhMucChaId=DanhMuc.Id);");
    sql("UPDATE MaGiamGia SET TrangThai=0 WHERE MaCoupon IN ("+['','-EXP','-USED','-BAD'].map(s=>q('QA-PM-'+rid+s)).join(',')+"); UPDATE NhanVien SET TrangThai=0,BiKhoa=1 WHERE Id="+admin.id+" AND Email="+q(admin.email)+" AND GhiChu='QA Postman';");
  }catch(e){cleanupErrors.push(redact(e.message));}
}
async function mainRun(){
  try{
    assert(collection.item.flatMap(g=>g.item).length===120,'Expected exactly 120 cases');
    await http('GET','/health',null,null,200);
    assert(sql("SELECT COUNT(*) FROM SanPham WHERE MaSanPham='QA-KS-001' AND TenSanPham="+q('Áo thun cotton bé trai'))==='1','Not KidStyle seeded local DB');
    assert(sql("SELECT COUNT(*) FROM NhaCungCap WHERE MaNhaCungCap='QA-NCC-01'")==='1','Missing QA seed supplier');
    const seed=num(sql("SELECT Id FROM SanPham WHERE MaSanPham='QA-KS-001'"));
    const category=num(sql("SELECT Id FROM DanhMuc WHERE Slug='ao-be-trai'"));
    baselineCoupon=Number(sql("SELECT DaSuDung FROM MaGiamGia WHERE MaCoupon='QA10'"));
    admin=mkAccount('admin',true);main=mkAccount('main');other=mkAccount('other');reg={email:'qa-pm-'+lower+'reg@kidstyle.test',name:'Postman QA '+rid,password:password(),phone:phone()};
    product=mkProduct('SHOP');adminProduct=mkProduct('ORDER');
    coupon('-EXP',true,0);coupon('-USED',false,1);
    await login(admin);await login(other);
    const adminOrderId=await adminOrder(other,adminProduct);const adminCancelId=await adminOrder(other,adminProduct);
    const otp=await mockOtp(reg);
    const vals={base_url:base,qa_ready:'yes',run_id:rid,seed_product_id:seed,fixture_category_id:category,fixture_product_id:product.id,variant_id:product.variantId,admin_email:admin.email,admin_password:admin.password,customer_email:main.email,customer_password:main.password,customer_id:main.id,customer_phone:main.phone,other_email:other.email,other_password:other.password,other_customer_id:other.id,registration_email:reg.email,registration_password:reg.password,registration_phone:reg.phone,registration_otp:otp,admin_order_id:adminOrderId,admin_cancel_id:adminCancelId,date_start:new Date(Date.now()-86400000).toISOString(),date_end:new Date(Date.now()+86400000).toISOString()};
    const environment={name:'KidStyle Local Runtime',values:Object.entries(vals).map(([key,value])=>({key,value:String(value),enabled:true}))};
    // Individual Send regression: start with only local login credentials, no JWT or QA-ready flag.
    const smokeNames=['TC-API-02-01','TC-API-02-02','TC-API-02-03','TC-API-02-04'];
    const smokeCollection={...collection,item:collection.item.flatMap(g=>g.item).filter(i=>smokeNames.includes(i.name.split(' ')[0]))};
    const smokeEnvironment={name:'KidStyle Local',values:environment.values.filter(v=>['base_url','admin_email','admin_password','customer_email','customer_password'].includes(v.key))};
    const smoke=await new Promise((resolve,reject)=>newman.run({collection:smokeCollection,environment:smokeEnvironment,reporters:[],timeoutRequest:25000,timeoutScript:15000},(err,result)=>err?reject(err):resolve(result)));
    const smokeExec=[...new Map((smoke.run.executions||[]).map(e=>[e.item.name,e])).values()];
    const smokeEvidence=smokeExec.map(e=>({case:e.item.name,status:e.response?.code??null,assertions:(e.assertions||[]).length,failed:(e.assertions||[]).filter(a=>a.error).length}));
    console.log('AUTO_AUTH_SMOKE '+JSON.stringify(smokeEvidence));
    assert(smokeExec.length===4&&smokeEvidence.map(e=>e.status).join(',')==='200,401,403,404'&&smokeEvidence.every(e=>e.assertions>0&&!e.failed)&&!smoke.run.failures.length,'Individual Send auto-auth regression failed');
    console.log('QA fixtures ready; executing 120 local Postman cases: '+rid);
    const summary=await new Promise((resolve,reject)=>{newman.run({collection,environment,reporters:[],timeoutRequest:25000,timeoutScript:15000,delayRequest:60},(err,s)=>err?reject(err):resolve(s));});
    const execs=summary.run.executions||[], failures=summary.run.failures||[];
    const byName=new Map(execs.map(e=>[e.item.name,e]));
    rows=collection.item.flatMap(g=>g.item).map(x=>{
      const e=byName.get(x.name);
      if(!e)return {name:x.name,result:'NOT RUN',http:null,assertions:0,failedAssertions:0,message:'No execution evidence'};
      const a=e.assertions||[],f=a.filter(t=>t.error),related=failures.filter(t=>t.source?.name===x.name||t.parent?.name===x.name);
      const msg=[...f.map(t=>t.error?.message),...related.map(t=>t.error?.message)].filter(Boolean).map(redact).filter((v,i,a)=>a.indexOf(v)===i).join(' | ');
      const result=!e.response||!a.length?(related.length?'ERROR':'NOT RUN'):f.length||related.length?'FAIL':'PASS';
      return {name:x.name,result,http:e.response?.code??null,assertions:a.length,failedAssertions:f.length,message:msg};
    });
    const db=(n,actual,expected)=>dbChecks.push({name:n,actual,expected,pass:String(actual)===String(expected)});
    db('Registration exactly one verified account',sql("SELECT COUNT(*) FROM NguoiDung WHERE Email="+q(reg.email)+" AND EmailDaXacThuc=1;"),1);
    db('Customer order exactly one cancelled',sql("SELECT COUNT(*) FROM DonHang WHERE NguoiDungId="+main.id+" AND GhiChu="+q('QA-PM-'+rid)+" AND TrangThai='cancelled' AND TongTien=262200;"),1);
    db('Customer total order count',sql("SELECT COUNT(*) FROM DonHang WHERE NguoiDungId="+main.id+";"),1);
    db('Cart cleared',sql("SELECT COUNT(*) FROM GioHang WHERE NguoiDungId="+main.id+";"),0);
    db('QA product stock after cancel',sql("SELECT TonKho FROM SanPham WHERE Id="+product.id+";"),16);
    db('QA white variant after cancel',sql("SELECT SoLuong FROM TonKhoBienThe WHERE Id="+product.variantId+";"),12);
    db('QA reserved quantity after cancel',sql("SELECT SUM(SoLuongDaGiu) FROM TonKhoBienThe WHERE SanPhamId="+product.id+";"),0);
    db('QA10 usage restored',sql("SELECT DaSuDung FROM MaGiamGia WHERE MaCoupon='QA10';"),baselineCoupon);
    db('Admin completed order',sql("SELECT TrangThai FROM DonHang WHERE Id="+adminOrderId+";"),'completed');
    db('Admin cancelled order',sql("SELECT TrangThai FROM DonHang WHERE Id="+adminCancelId+";"),'cancelled');
    db('Admin order stock restored for cancelled only',sql("SELECT TonKho FROM SanPham WHERE Id="+adminProduct.id+";"),11);
  }catch(e){setupError=redact(e.message);console.log('Execution problem: '+setupError);}
  finally{await cleanup();const t=saveReport();process.exitCode=setupError||cleanupErrors.length||dbChecks.some(d=>!d.pass)||t.pass!==120?1:0;}
}
mainRun().catch(e=>{console.error(redact(e.message));process.exitCode=1;});
