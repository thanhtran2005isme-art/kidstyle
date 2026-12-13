package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.driver.DriverFactory
import org.openqa.selenium.By

class HomeChecks extends MarketingChecks {
  final String img='/images/qa/banner-ts12.png'
  void home(){go('/',css('.home-page'));W.waitForElementNotPresent(x("//p[normalize-space(.)='Đang tải sản phẩm...']"),40);visible(css('.home-page .ivy-product-card'));assert W.getText(css('.main-header .logo')).contains('KidStyle')}
  void imageOK(TestObject t){visible(t);W.scrollToElement(t,10);assert W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth>0",[W.findWebElement(t,5)])}
  void checkCatalog(String condition,boolean fresh=false,boolean sale=false){
    Set expected=QaFixtures.sql("SELECT Id FROM SanPham WHERE TrangThai='active' AND GioiTinh='Tre em' AND "+condition+" ORDER BY Id;").readLines().findAll{it==~ /[0-9]+/}.toSet()
    assert !expected.isEmpty()
    W.waitForElementNotPresent(css('.pd-loading-shimmer'),45);visible(css('.plp-grid .ivy-product-card'))
    def next=x("//button[normalize-space(.)='›']");Set actual=[] as Set
    for(int i=0;i<100;i++){
      visible(css('.plp-grid .ivy-product-card'))
      W.findWebElements(css('.plp-grid .ivy-product-card'),5).each{el->
        String id=el.findElement(By.cssSelector('.ivy-card-name')).getAttribute('href').tokenize('/').last()
        assert id==~ /[0-9]+/;assert actual.add(id):'Duplicate product across catalog pages'
        long price=money(el.findElement(By.cssSelector('.ivy-price-current')).text);assert price>0
        if(fresh)assert !el.findElements(By.cssSelector('.ivy-badge-new')).isEmpty()
        if(sale){assert !el.findElements(By.cssSelector('.ivy-badge-sale')).isEmpty();assert money(el.findElement(By.cssSelector('.ivy-price-old')).text)>price}
      }
      if(!W.verifyElementPresent(next,1,FH.OPTIONAL)||!W.findWebElement(next,5).isEnabled())break
      click(next);W.waitForElementNotPresent(css('.pd-loading-shimmer'),45)
    }
    assert actual==expected:'Catalog ids expected '+expected.size()+', actual '+actual.size()
    W.comment('Catalog verified '+actual.size()+' active products against local DB')
  }
  void categoryMenu(String name,boolean mobile=false){
    if(mobile){
      click(css('.main-header .mobile-menu-btn'));visible(css('.mobile-drawer.open'))
      def details=x("//aside[contains(@class,'mobile-drawer')]//details[.//a[normalize-space(.)='"+name+"']]/summary");click(details)
      click(x("//aside[contains(@class,'mobile-drawer')]//a[normalize-space(.)='"+name+"']"))
    }else{
      W.mouseOver(css('.mega-menu .has-mega-dropdown'));click(x("//div[contains(@class,'mega-dropdown')]//a[normalize-space(.)='"+name+"']"))
    }
    W.verifyMatch(W.getUrl(),'.*/products\\?.*category=.*',true)
    assert java.net.URLDecoder.decode(W.getUrl(),'UTF-8').contains('category='+name)
  }
  @Keyword
  void runHome(int tc){
    QaFixtures.guard();String title='QA Banner TS15 '+nonce();boolean seeded=false
    W.openBrowser('');W.maximizeWindow()
    try{
      switch(tc){
        case 1:
          home();imageOK(css('.home-page > section:first-of-type img'));visible(x("//h2[normalize-space(.)='Danh mục sản phẩm']"));visible(x("//h2[normalize-space(.)='Sản phẩm mới']"))
          W.findWebElements(css('.home-page .ivy-product-card'),5).each{el->assert money(el.findElement(By.cssSelector('.ivy-price-current')).text)>0;W.executeJavaScript("arguments[0].scrollIntoView({block:'center'})",[el]);def image=el.findElement(By.cssSelector('.ivy-card-image img'));assert W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth>0",[image])};break
        case 2:
          QaFixtures.sql("INSERT INTO Banner(TieuDe,HinhAnh,LienKet,LoaiBanner,ViTri,ThuTu,TrangThai) VALUES("+QaFixtures.q(title)+","+QaFixtures.q(img)+",'/products','slider','homepage',0,'active');");seeded=true
          home();def hero=x("//div[contains(@class,'home-page')]/section[1]//img[@alt='"+title+"']");imageOK(hero);assert W.getAttribute(hero,'src').endsWith(img);click(hero);W.verifyEqual(W.getUrl(),base+'/products');visible(css('.plp-grid .ivy-product-card'));break
        case 3:
          home();categoryMenu('Áo bé trai');checkCatalog("(DanhMuc='Áo bé trai' OR DanhMucPhu='Áo bé trai')");break
        case 4:
          home();click(x("//div[contains(@class,'home-page')]//a[normalize-space(.)='Áo bé gái']"));assert java.net.URLDecoder.decode(W.getUrl(),'UTF-8').contains('category=Áo bé gái');checkCatalog("(DanhMuc='Áo bé gái' OR DanhMucPhu='Áo bé gái')");break
        case 5:
          home();click(x("//nav[@class='mega-menu']//a[normalize-space(.)='HÀNG MỚI']"));assert W.getUrl().contains('isNew=true');checkCatalog("LaSanPhamMoi=1",true);break
        case 6:
          home();click(x("//nav[@class='mega-menu']//a[normalize-space(.)='KHUYẾN MÃI']"));assert W.getUrl().contains('isSale=true');checkCatalog("DangGiamGia=1",false,true);break
        case 7:
          ['terms','privacy','shopping','returns'].each{slug->home();def link=css("footer a[href='/pages/"+slug+"']");W.scrollToElement(link,10);click(link);W.verifyEqual(W.getUrl(),base+'/pages/'+slug);visible(css('article h1'));assert W.getText(css('article')).length()>100;assert !W.getText(css('article h1')).contains('Không tìm thấy');W.takeScreenshot()};break
        case 8:
          home();def d=DriverFactory.getWebDriver();def cdp=d.getClass().getMethod('executeCdpCommand',String,Map)
          cdp.invoke(d,'Emulation.setDeviceMetricsOverride',[width:375,height:720,screenWidth:375,screenHeight:720,deviceScaleFactor:1,mobile:true])
          W.refresh();visible(css('.home-page'));visible(css('.main-header .mobile-menu-btn'))
          def metrics=W.executeJavaScript("return {innerW:innerWidth,innerH:innerHeight,clientW:document.documentElement.clientWidth,clientH:document.documentElement.clientHeight,screenW:screen.width,screenH:screen.height,visualW:visualViewport.width,visualH:visualViewport.height,scrollW:document.documentElement.scrollWidth}",[])
          W.comment('Mobile viewport: '+metrics)
          assert metrics.screenW==375 && metrics.screenH==720 && metrics.clientW==375 && metrics.clientH==720:'Unexpected mobile viewport '+metrics
          if(metrics.scrollW>376){
            def overflow=W.executeJavaScript("return [...document.querySelectorAll('body *')].map(e=>{const r=e.getBoundingClientRect(),s=getComputedStyle(e);return {tag:e.tagName,cls:typeof e.className==='string'?e.className:'svg',left:Math.round(r.left),right:Math.round(r.right),width:Math.round(r.width),scroll:e.scrollWidth,display:s.display,position:s.position}}).filter(x=>x.width>0 && x.right>376 && x.left>=0).sort((a,b)=>b.right-a.right).slice(0,16)",[])
            assert false:'Homepage horizontal overflow '+metrics+' elements '+overflow
          }
          categoryMenu('Áo bé trai',true);checkCatalog("(DanhMuc='Áo bé trai' OR DanhMucPhu='Áo bé trai')")
          W.verifyElementNotPresent(css('.mobile-drawer.open'),2);assert W.executeJavaScript("return document.documentElement.scrollWidth<=375+1 && document.documentElement.clientWidth===375 && document.body.style.overflow!=='hidden'",[])
          click(css('.main-header .mobile-menu-btn'));visible(css('.mobile-drawer.open'));click(css('.mobile-drawer-close'));W.verifyElementNotPresent(css('.mobile-drawer.open'),2);def unlock=null
          for(int attempt=0;attempt<5;attempt++){
            unlock=W.executeJavaScript("const e=document.scrollingElement;return {overflow:getComputedStyle(document.body).overflowY,rootOverflow:getComputedStyle(document.documentElement).overflowY,height:e.scrollHeight,client:e.clientHeight,y:e.scrollTop}",[])
            if(unlock.overflow!='hidden' && unlock.rootOverflow!='hidden')break
            W.delay(1)
          }
          assert unlock.overflow!='hidden' && unlock.rootOverflow!='hidden':'Scroll remains locked '+unlock
          assert unlock.height>unlock.client:'Catalog has no scrollable content '+unlock
          W.executeJavaScript("window.scrollTo({top:Math.min(600,document.scrollingElement.scrollHeight-document.scrollingElement.clientHeight),left:0,behavior:'instant'})",[])
          def scroll=null
          for(int attempt=0;attempt<5;attempt++){
            scroll=W.executeJavaScript("const e=document.scrollingElement;return {y:e.scrollTop,w:document.documentElement.scrollWidth,clientW:document.documentElement.clientWidth,h:e.scrollHeight,clientH:e.clientHeight,bodyOverflow:getComputedStyle(document.body).overflowY}",[])
            if(scroll.y>0)break
            W.delay(1)
          }
          W.comment('Post-close scroll: '+scroll)
          assert scroll.y>0 && scroll.w<=376 && scroll.clientW==375:'Mobile scroll failed '+scroll;W.takeScreenshot();cdp.invoke(d,'Emulation.clearDeviceMetricsOverride',[:]);break
        default: assert false:'Unknown TS15'
      }
      W.takeScreenshot()
    }finally{try{if(seeded)QaFixtures.sql("DELETE FROM Banner WHERE TieuDe="+QaFixtures.q(title)+" AND HinhAnh="+QaFixtures.q(img)+";")}finally{W.closeBrowser()}}
  }
}
