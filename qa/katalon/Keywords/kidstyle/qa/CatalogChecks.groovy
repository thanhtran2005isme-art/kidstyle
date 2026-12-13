package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.Keys

class CatalogChecks extends MarketingChecks {
  String sql(String s){QaFixtures.sql(s)}
  String q(Object v){QaFixtures.q(v)}
  String scope="p.TrangThai='active' AND p.GioiTinh='Tre em'"
  String seed="p.MaSanPham REGEXP '^QA-KS-[0-9]{3}\"
  TestObject filter(String title){x("//aside[contains(@class,'plp-sidebar')]//button[normalize-space(.)='"+title+"']")}
  TestObject radio(String title){x("//aside[contains(@class,'plp-sidebar')]//label[span[normalize-space(.)='"+title+"']]")}
  TestObject sort(){css("select[aria-label='Sắp xếp sản phẩm']")}
  TestObject pageSize(){css("select[aria-label='Số sản phẩm mỗi trang']")}
  TestObject resultReady(){css(".plp-results[aria-busy='false']")}
  void catalogPage(String suffix=''){
    go('/products'+suffix,css('.plp-total'));visible(resultReady())
    W.verifyElementNotPresent(css('.plp-results [role=alert]'),1)
  }
  String variant(List sizes=[],List colors=[]){
    String condition="v.SanPhamId=p.Id AND v.SoLuong>v.SoLuongDaGiu"
    if(sizes)condition+=" AND v.KichCo IN ("+sizes.collect{q(it)}.join(',')+")"
    if(colors)condition+=" AND v.MauSac IN ("+colors.collect{q(it)}.join(',')+")"
    "EXISTS(SELECT 1 FROM TonKhoBienThe v WHERE "+condition+")"
  }
  List expected(String condition='1=1',String order='newest'){
    String sorting=order=='price-asc'?'p.Gia ASC,p.Id ASC':order=='price-desc'?'p.Gia DESC,p.Id ASC':'p.NgayTao DESC,p.Id ASC'
    sql("SELECT p.Id,p.Gia,p.MaSanPham FROM SanPham p WHERE "+scope+" AND ("+condition+") ORDER BY "+sorting+";").readLines().findAll{it}.collect{line->def v=line.split('\t');[id:Long.parseLong(v[0]),price:Long.parseLong(v[1]),sku:v[2]]}
  }
  List seedRows(List rows){rows.findAll{it.sku==~ /QA-KS-[0-9]{3}/}}
  void baseline(List rows,int count,List keys=[]){
    List seeds=seedRows(rows);assert seeds.size()==count:'Seed subset expected '+count+', actual '+seeds.size()
    if(keys)assert seeds.collect{it.sku}.toSet()==keys.toSet()
    W.comment("Seed "+seeds.size()+", catalog actual "+rows.size()+" (prior QA products preserved)")
  }
  Map snapshot(){
    W.executeJavaScript("const r=document.querySelector('.plp-results'),t=document.querySelector('.plp-total strong');return {busy:r?.getAttribute('aria-busy'),error:!!r?.querySelector('[role=alert]'),total:t?Number(t.textContent):null,page:Number(r?.querySelector('[aria-current=page]')?.textContent||1),rows:[...document.querySelectorAll('.plp-grid .ivy-product-card')].map(e=>({id:Number(e.querySelector('.ivy-card-name').getAttribute('href').split('/').pop()),price:Number(e.querySelector('.ivy-price-current').textContent.replace(/[^0-9]/g,''))})),empty:!![...(r?.querySelectorAll('h3')||[])].find(e=>e.textContent.trim()==='Không có sản phẩm nào phù hợp')}",[])
  }
  Map waitPage(List rows,int page=1,int size=24){
    List target=rows.drop((page-1)*size).take(size).collect{[id:it.id,price:it.price]}
    Map actual=null
    for(int i=0;i<30;i++){
      actual=snapshot()
      if(actual.busy=='false'&&!actual.error&&actual.total==rows.size()&&actual.page==page&&actual.rows==target&&(rows? !actual.empty:actual.empty))return actual
      W.delay(1)
    }
    assert false:"Catalog page "+page+" expected "+[total:rows.size(),rows:target]+" actual "+actual
    actual
  }
  void verifyCatalog(List rows,int size=24,boolean returnFirst=false){
    List ids=[];int pages=Math.max(1,(int)Math.ceil(rows.size()/((double)size)))
    for(int p=1;p<=pages;p++){
      def current=waitPage(rows,p,size);ids.addAll(current.rows.collect{it.id})
      W.takeScreenshot()
      if(p<pages)click(css("button[aria-label='Trang sau']"))
    }
    assert ids==rows.collect{it.id};assert ids.toSet().size()==ids.size()
    if(returnFirst){for(int p=pages;p>1;p--){click(css("button[aria-label='Trang trước']"));waitPage(rows,p-1,size)}}
  }
  void searchText(String key){
    def t=css("input[aria-label='Tìm kiếm sản phẩm']")
    type(t,key);W.sendKeys(t,Keys.ENTER.toString())
    visible(x("//p[normalize-space(.)='Kết quả tìm kiếm: "+key+"']"))
  }
  void choose(String title){click(filter(title));W.verifyEqual(W.getAttribute(filter(title),'aria-pressed'),'true')}
  void choosePrice(String title){visible(radio(title));W.scrollToElement(radio(title),10);click(radio(title));assert W.findWebElement(x("//aside[contains(@class,'plp-sidebar')]//label[span[normalize-space(.)='"+title+"']]/input"),5).isSelected()}
  @Keyword
  void runCatalog(int tc){
    QaFixtures.guard();Map extra=null
    W.openBrowser('');W.maximizeWindow()
    try{
      assert sql("SELECT COUNT(*) FROM SanPham p WHERE "+seed+";")=='12'
      assert sql("SELECT COUNT(*) FROM TonKhoBienThe v JOIN SanPham p ON p.Id=v.SanPhamId WHERE "+seed+";")=='72'
      if(tc==18)extra=QaFixtures.product('QA-FX-TS18-'+nonce(),'Áo QA phân trang '+nonce(),2,149000)
      catalogPage()
      List rows=[]
      switch(tc){
        case 1: rows=expected();baseline(rows,12);verifyCatalog(rows);break
        case 2: searchText('polo');rows=expected("(p.TenSanPham LIKE '%polo%' OR p.MoTaChiTiet LIKE '%polo%')");baseline(rows,1,['QA-KS-002']);verifyCatalog(rows);break
        case 3: String name='Áo thun cotton bé trai';searchText(name);rows=expected("(p.TenSanPham LIKE "+q('%'+name+'%')+" OR p.MoTaChiTiet LIKE "+q('%'+name+'%')+")");baseline(rows,1,['QA-KS-001']);verifyCatalog(rows);break
        case 4: searchText('QA-NOT-FOUND-999');rows=expected("(p.TenSanPham LIKE '%QA-NOT-FOUND-999%' OR p.MoTaChiTiet LIKE '%QA-NOT-FOUND-999%')");assert !rows;verifyCatalog(rows);break
        case 5: W.navigateToUrl(base+'/products?category='+java.net.URLEncoder.encode('Áo bé trai','UTF-8'));rows=expected("(p.DanhMuc="+q('Áo bé trai')+" OR p.DanhMucPhu="+q('Áo bé trai')+")");baseline(rows,2,['QA-KS-001','QA-KS-002']);verifyCatalog(rows);break
        case 6: W.navigateToUrl(base+'/products?ageGroup='+java.net.URLEncoder.encode('3-5 tuổi','UTF-8'));rows=expected("p.NhomTuoi="+q('3-5 tuổi'));baseline(rows,5);verifyCatalog(rows);break
        case 7: choosePrice('Dưới 200k');rows=expected('p.Gia BETWEEN 0 AND 200000');baseline(rows,8);assert rows.every{it.price<=200000};verifyCatalog(rows);break
        case 8: choosePrice('200k - 500k');rows=expected('p.Gia BETWEEN 200000 AND 500000');baseline(rows,4);assert rows.every{it.price>=200000&&it.price<=500000};verifyCatalog(rows);break
        case 9: choose('56');rows=expected(variant(['56']));baseline(rows,1,['QA-KS-009']);verifyCatalog(rows);break
        case 10: choose('Đen');rows=expected(variant([],['Đen']));baseline(rows,2,['QA-KS-004','QA-KS-012']);verifyCatalog(rows);break
        case 11: choose('29');rows=expected(variant(['29']));baseline(rows,1,['QA-KS-012']);verifyCatalog(rows);break
        case 12: choose('29');choose('Đen');rows=expected(variant(['29'],['Đen']));baseline(rows,1,['QA-KS-012']);verifyCatalog(rows);break
        case 13: choose('56');choose('Đen');rows=expected(variant(['56'],['Đen']));assert !rows;verifyCatalog(rows);break
        case 14: choose('56');choose('29');rows=expected(variant(['56','29']));baseline(rows,2,['QA-KS-009','QA-KS-012']);verifyCatalog(rows);break
        case 15: choose('56');choose('Đen');waitPage(expected(variant(['56'],['Đen'])));click(b('Xóa lọc'));rows=expected();baseline(rows,12);verifyCatalog(rows);W.verifyEqual(W.getAttribute(filter('56'),'aria-pressed'),'false');W.verifyEqual(W.getAttribute(filter('Đen'),'aria-pressed'),'false');break
        case 16: W.selectOptionByValue(pageSize(),'12',false);W.selectOptionByValue(sort(),'price-asc',false);rows=expected('1=1','price-asc');baseline(rows,12);assert seedRows(rows).first().price==119000;verifyCatalog(rows,12);break
        case 17: W.selectOptionByValue(pageSize(),'12',false);W.selectOptionByValue(sort(),'price-desc',false);rows=expected('1=1','price-desc');baseline(rows,12);assert seedRows(rows).first().price==329000;verifyCatalog(rows,12);break
        case 18: W.selectOptionByValue(pageSize(),'12',false);rows=expected();baseline(rows,12);assert rows.size()>=13;assert rows.any{it.id==extra.id};verifyCatalog(rows,12,true);break
        default: assert false:'Unknown TS18'
      }
    }finally{try{QaFixtures.hide(extra);if(extra)QaFixtures.removeProduct(extra)}finally{W.closeBrowser()}}
  }
}
"
  TestObject filter(String title){x("//aside[contains(@class,'plp-sidebar')]//button[normalize-space(.)='"+title+"']")}
  TestObject radio(String title){x("//aside[contains(@class,'plp-sidebar')]//label[span[normalize-space(.)='"+title+"']]")}
  TestObject sort(){css("select[aria-label='Sắp xếp sản phẩm']")}
  TestObject pageSize(){css("select[aria-label='Số sản phẩm mỗi trang']")}
  TestObject resultReady(){css(".plp-results[aria-busy='false']")}
  void catalogPage(String suffix=''){
    go('/products'+suffix,css('.plp-total'));visible(resultReady())
    W.verifyElementNotPresent(css('.plp-results [role=alert]'),1)
  }
  String variant(List sizes=[],List colors=[]){
    String condition="v.SanPhamId=p.Id AND v.SoLuong>v.SoLuongDaGiu"
    if(sizes)condition+=" AND v.KichCo IN ("+sizes.collect{q(it)}.join(',')+")"
    if(colors)condition+=" AND v.MauSac IN ("+colors.collect{q(it)}.join(',')+")"
    "EXISTS(SELECT 1 FROM TonKhoBienThe v WHERE "+condition+")"
  }
  List expected(String condition='1=1',String order='newest'){
    String sorting=order=='price-asc'?'p.Gia ASC,p.Id ASC':order=='price-desc'?'p.Gia DESC,p.Id ASC':'p.NgayTao DESC,p.Id ASC'
    sql("SELECT p.Id,p.Gia,p.MaSanPham FROM SanPham p WHERE "+scope+" AND ("+condition+") ORDER BY "+sorting+";").readLines().findAll{it}.collect{line->def v=line.split('\t');[id:Long.parseLong(v[0]),price:Long.parseLong(v[1]),sku:v[2]]}
  }
  List seedRows(List rows){rows.findAll{it.sku==~ /QA-KS-[0-9]{3}/}}
  void baseline(List rows,int count,List keys=[]){
    List seeds=seedRows(rows);assert seeds.size()==count:'Seed subset expected '+count+', actual '+seeds.size()
    if(keys)assert seeds.collect{it.sku}.toSet()==keys.toSet()
    W.comment("Seed "+seeds.size()+", catalog actual "+rows.size()+" (prior QA products preserved)")
  }
  Map snapshot(){
    W.executeJavaScript("const r=document.querySelector('.plp-results'),t=document.querySelector('.plp-total strong');return {busy:r?.getAttribute('aria-busy'),error:!!r?.querySelector('[role=alert]'),total:t?Number(t.textContent):null,page:Number(r?.querySelector('[aria-current=page]')?.textContent||1),rows:[...document.querySelectorAll('.plp-grid .ivy-product-card')].map(e=>({id:Number(e.querySelector('.ivy-card-name').getAttribute('href').split('/').pop()),price:Number(e.querySelector('.ivy-price-current').textContent.replace(/[^0-9]/g,''))})),empty:!![...(r?.querySelectorAll('h3')||[])].find(e=>e.textContent.trim()==='Không có sản phẩm nào phù hợp')}",[])
  }
  Map waitPage(List rows,int page=1,int size=24){
    List target=rows.drop((page-1)*size).take(size).collect{[id:it.id,price:it.price]}
    Map actual=null
    for(int i=0;i<30;i++){
      actual=snapshot()
      if(actual.busy=='false'&&!actual.error&&actual.total==rows.size()&&actual.page==page&&actual.rows==target&&(rows? !actual.empty:actual.empty))return actual
      W.delay(1)
    }
    assert false:"Catalog page "+page+" expected "+[total:rows.size(),rows:target]+" actual "+actual
    actual
  }
  void verifyCatalog(List rows,int size=24,boolean returnFirst=false){
    List ids=[];int pages=Math.max(1,(int)Math.ceil(rows.size()/((double)size)))
    for(int p=1;p<=pages;p++){
      def current=waitPage(rows,p,size);ids.addAll(current.rows.collect{it.id})
      W.takeScreenshot()
      if(p<pages)click(css("button[aria-label='Trang sau']"))
    }
    assert ids==rows.collect{it.id};assert ids.toSet().size()==ids.size()
    if(returnFirst){for(int p=pages;p>1;p--){click(css("button[aria-label='Trang trước']"));waitPage(rows,p-1,size)}}
  }
  void searchText(String key){
    def t=css("input[aria-label='Tìm kiếm sản phẩm']")
    type(t,key);W.sendKeys(t,Keys.ENTER.toString())
    visible(x("//p[normalize-space(.)='Kết quả tìm kiếm: "+key+"']"))
  }
  void choose(String title){click(filter(title));W.verifyEqual(W.getAttribute(filter(title),'aria-pressed'),'true')}
  void choosePrice(String title){visible(radio(title));W.scrollToElement(radio(title),10);click(radio(title));assert W.findWebElement(x("//aside[contains(@class,'plp-sidebar')]//label[span[normalize-space(.)='"+title+"']]/input"),5).isSelected()}
  @Keyword
  void runCatalog(int tc){
    QaFixtures.guard();Map extra=null
    W.openBrowser('');W.maximizeWindow()
    try{
      assert sql("SELECT COUNT(*) FROM SanPham p WHERE "+seed+";")=='12'
      assert sql("SELECT COUNT(*) FROM TonKhoBienThe v JOIN SanPham p ON p.Id=v.SanPhamId WHERE "+seed+";")=='72'
      if(tc==18)extra=QaFixtures.product('QA-FX-TS18-'+nonce(),'Áo QA phân trang '+nonce(),2,149000)
      catalogPage()
      List rows=[]
      switch(tc){
        case 1: rows=expected();baseline(rows,12);verifyCatalog(rows);break
        case 2: searchText('polo');rows=expected("(p.TenSanPham LIKE '%polo%' OR p.MoTaChiTiet LIKE '%polo%')");baseline(rows,1,['QA-KS-002']);verifyCatalog(rows);break
        case 3: String name='Áo thun cotton bé trai';searchText(name);rows=expected("(p.TenSanPham LIKE "+q('%'+name+'%')+" OR p.MoTaChiTiet LIKE "+q('%'+name+'%')+")");baseline(rows,1,['QA-KS-001']);verifyCatalog(rows);break
        case 4: searchText('QA-NOT-FOUND-999');rows=expected("(p.TenSanPham LIKE '%QA-NOT-FOUND-999%' OR p.MoTaChiTiet LIKE '%QA-NOT-FOUND-999%')");assert !rows;verifyCatalog(rows);break
        case 5: W.navigateToUrl(base+'/products?category='+java.net.URLEncoder.encode('Áo bé trai','UTF-8'));rows=expected("(p.DanhMuc="+q('Áo bé trai')+" OR p.DanhMucPhu="+q('Áo bé trai')+")");baseline(rows,2,['QA-KS-001','QA-KS-002']);verifyCatalog(rows);break
        case 6: W.navigateToUrl(base+'/products?ageGroup='+java.net.URLEncoder.encode('3-5 tuổi','UTF-8'));rows=expected("p.NhomTuoi="+q('3-5 tuổi'));baseline(rows,5);verifyCatalog(rows);break
        case 7: choosePrice('Dưới 200k');rows=expected('p.Gia BETWEEN 0 AND 200000');baseline(rows,8);assert rows.every{it.price<=200000};verifyCatalog(rows);break
        case 8: choosePrice('200k - 500k');rows=expected('p.Gia BETWEEN 200000 AND 500000');baseline(rows,4);assert rows.every{it.price>=200000&&it.price<=500000};verifyCatalog(rows);break
        case 9: choose('56');rows=expected(variant(['56']));baseline(rows,1,['QA-KS-009']);verifyCatalog(rows);break
        case 10: choose('Đen');rows=expected(variant([],['Đen']));baseline(rows,2,['QA-KS-004','QA-KS-012']);verifyCatalog(rows);break
        case 11: choose('29');rows=expected(variant(['29']));baseline(rows,1,['QA-KS-012']);verifyCatalog(rows);break
        case 12: choose('29');choose('Đen');rows=expected(variant(['29'],['Đen']));baseline(rows,1,['QA-KS-012']);verifyCatalog(rows);break
        case 13: choose('56');choose('Đen');rows=expected(variant(['56'],['Đen']));assert !rows;verifyCatalog(rows);break
        case 14: choose('56');choose('29');rows=expected(variant(['56','29']));baseline(rows,2,['QA-KS-009','QA-KS-012']);verifyCatalog(rows);break
        case 15: choose('56');choose('Đen');waitPage(expected(variant(['56'],['Đen'])));click(b('Xóa lọc'));rows=expected();baseline(rows,12);verifyCatalog(rows);W.verifyEqual(W.getAttribute(filter('56'),'aria-pressed'),'false');W.verifyEqual(W.getAttribute(filter('Đen'),'aria-pressed'),'false');break
        case 16: W.selectOptionByValue(pageSize(),'12',false);W.selectOptionByValue(sort(),'price-asc',false);rows=expected('1=1','price-asc');baseline(rows,12);assert seedRows(rows).first().price==119000;verifyCatalog(rows,12);break
        case 17: W.selectOptionByValue(pageSize(),'12',false);W.selectOptionByValue(sort(),'price-desc',false);rows=expected('1=1','price-desc');baseline(rows,12);assert seedRows(rows).first().price==329000;verifyCatalog(rows,12);break
        case 18: W.selectOptionByValue(pageSize(),'12',false);rows=expected();baseline(rows,12);assert rows.size()>=13;assert rows.any{it.id==extra.id};verifyCatalog(rows,12,true);break
        default: assert false:'Unknown TS18'
      }
    }finally{try{QaFixtures.hide(extra);if(extra)QaFixtures.removeProduct(extra)}finally{W.closeBrowser()}}
  }
}
