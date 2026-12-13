package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.util.KeywordUtil
import org.openqa.selenium.By

class BannerChecks extends MarketingChecks {
  final String img='/images/qa/banner-ts12.png'
  final String sale='/products?isSale=true'
  TestObject card(String title){x("//article[contains(@class,'banner-card') and .//h3[normalize-space(.)='"+title+"']]")}
  TestObject field(String label,String tag='input'){x("//div[contains(@class,'admin-page-dialog-overlay')]//div[contains(@class,'form-group')][label[normalize-space(.)='"+label+"']]/"+tag)}
  TestObject buttonAt(String title,int index){x("//article[contains(@class,'banner-card') and .//h3[normalize-space(.)='"+title+"']]//div[@class='banner-actions']/button["+index+"]")}
  long count(String title){Long.parseLong(QaFixtures.sql("SELECT COUNT(*) FROM Banner WHERE TieuDe="+QaFixtures.q(title)+";"))}
  String bannerId(String title){QaFixtures.sql("SELECT Id FROM Banner WHERE TieuDe="+QaFixtures.q(title)+";")}
  void seed(String title,String state='active',String link='/products'){
    QaFixtures.guard();assert title.startsWith('QA Banner')
    assert state in ['active','inactive'];assert link in ['/products',sale]
    QaFixtures.sql("INSERT INTO Banner(TieuDe,HinhAnh,LienKet,LoaiBanner,ViTri,ThuTu,TrangThai) VALUES("+QaFixtures.q(title)+","+QaFixtures.q(img)+","+QaFixtures.q(link)+",'slider','homepage',0,"+QaFixtures.q(state)+");")
    assert count(title)==1
  }
  void cleanup(String title){assert title.startsWith('QA Banner');QaFixtures.sql("DELETE FROM Banner WHERE TieuDe="+QaFixtures.q(title)+" AND HinhAnh="+QaFixtures.q(img)+";")}
  void page(){
    go('/admin/banners',b('Thêm banner'))
    long expected=Long.parseLong(QaFixtures.sql("SELECT COUNT(*) FROM Banner WHERE LoaiBanner='slider';"))
    visible(x("//div[contains(@class,'banner-overview-meta')]/strong[normalize-space(.)='"+expected+"']"))
    if(expected==0)visible(css('.banner-empty-state'));else visible(css('.banners-grid .banner-card'))
  }
  void create(String title,boolean image=true){
    page();click(b('Thêm banner'));visible(field('Tiêu đề'))
    W.selectOptionByValue(field('Loai banner','select'),'slider',false);W.selectOptionByValue(field('Trang hiển thị','select'),'homepage',false)
    type(field('Tiêu đề'),title);if(image)type(field('URL hình ảnh'),img)
    type(field('Link nut chinh'),'/products');W.selectOptionByValue(field('Trạng thái','select'),'active',false)
  }
  void saveBanner(){click(b('Lưu banner'));W.waitForElementNotPresent(css('.admin-page-dialog-overlay'),30);W.verifyElementNotPresent(css('.admin-page-dialog-overlay'),2)}
  void verifyBanner(String title,String status,String link){
    page();visible(card(title));def el=W.findWebElement(card(title),5)
    assert el.findElement(By.cssSelector('.banner-status-badge')).getAttribute('class').split(' ').contains(status)
    assert el.findElement(By.cssSelector('.banner-meta')).text.contains(link)
    assert el.findElement(By.cssSelector('img')).getAttribute('src').endsWith(img)
    assert W.findWebElements(card(title),5).size()==1
  }
  void checkHome(String title,boolean expected,boolean follow=false){
    W.navigateToUrl(base+'/');visible(css('.home-page'));W.waitForElementNotPresent(x("//p[normalize-space(.)='Đang tải sản phẩm...']"),40)
    def hero=css('.home-page > section:first-of-type > a > img')
    visible(hero)
    if(expected){
      def target=x("//div[contains(@class,'home-page')]/section[1]//img[@alt='"+title+"']")
      visible(target);assert W.getAttribute(target,'src').endsWith(img)
      assert W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth > 0",[W.findWebElement(target,5)])
      if(follow){click(target);W.verifyEqual(W.getUrl(),base+sale)}
    }else{
      W.verifyElementNotPresent(x("//div[contains(@class,'home-page')]/section[1]//img[@alt='"+title+"']"),3)
      assert !W.getAttribute(hero,'src').endsWith(img)
      assert W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth > 0",[W.findWebElement(hero,5)])
      assert W.getAttribute(css('.home-page > section:first-of-type > a'),'href').startsWith(base+'/')
    }
  }
  @Keyword
  void runBanner(int tc){
    adminLogin()
    String suffix=nonce();String name='QA Banner '+suffix;String edited='QA Banner 2 '+suffix
    try{
      switch(tc){
        case 1:
          page();assert !W.getText(css('.banner-admin-page')).contains('NaN');break
        case 2:
          create(name,false)
          File png=File.createTempFile('kidstyle-banner-valid-','.png')
          String uploaded=''
          try{
            def image=new java.awt.image.BufferedImage(640,240,java.awt.image.BufferedImage.TYPE_INT_RGB)
            def g=image.createGraphics()
            try{g.setColor(java.awt.Color.BLUE);g.fillRect(0,0,640,240)}finally{g.dispose()}
            assert javax.imageio.ImageIO.write(image,'png',png)
            W.uploadFile(css('#banner-image-file'),png.absolutePath)
            visible(x("//input[@placeholder='https://example.com/hero-banner.jpg' and starts-with(@value,'/api/banner-images/')]"))
            uploaded=value(field('URL hình ảnh'))
            assert uploaded==~ /\/api\/banner-images\/[a-f0-9]{32}\.png/
            W.waitForElementClickable(b('Lưu banner'),30);saveBanner()
            page();visible(card(name));assert count(name)==1
            assert QaFixtures.sql("SELECT COUNT(*) FROM Banner WHERE TieuDe="+QaFixtures.q(name)+" AND HinhAnh="+QaFixtures.q(uploaded)+" AND LienKet='/products' AND TrangThai='active';")=='1'
            def target=x("//article[.//h3[normalize-space(.)='"+name+"']]//img")
            visible(target)
            for(int k=0;k<10;k++){if(W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth>0",[W.findWebElement(target,5)]))break;W.delay(1)}
            assert W.getAttribute(target,'src').endsWith(uploaded)
            assert W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth>0",[W.findWebElement(target,5)])
            W.takeScreenshot()
          }finally{
            png.delete()
            if(uploaded==~ /\/api\/banner-images\/[a-f0-9]{32}\.png/){
              QaFixtures.sql("DELETE FROM Banner WHERE TieuDe="+QaFixtures.q(name)+" AND HinhAnh="+QaFixtures.q(uploaded)+";")
              if(QaFixtures.sql("SELECT COUNT(*) FROM Banner WHERE HinhAnh="+QaFixtures.q(uploaded)+";")=='0'){
                File local=new File('C:/Users/Admin/Pictures/kidstyle/BACKEND/API.Admin/App_Data/banner-images',uploaded.tokenize('/').last())
                if(local.isFile())local.delete()
              }
            }
          }
          break
        case 3:
          create(name,false);click(b('Lưu banner'));visible(x("//*[contains(@class,'admin-ui-toast') and contains(normalize-space(.),'hình ảnh banner')]"));visible(field('URL hình ảnh'));assert count(name)==0;W.takeScreenshot();click(b('Hủy'));page();W.verifyElementNotPresent(card(name),2);break
        case 4:
          create(name,false)
          def upload=css('#banner-image-file')
          visible(upload)
          long before=Long.parseLong(QaFixtures.sql("SELECT COUNT(*) FROM Banner;"))
          File bad=File.createTempFile('kidstyle-banner-invalid-','.txt')
          File fake=File.createTempFile('kidstyle-banner-invalid-','.png')
          try{
            bad.setText('QA invalid image','UTF-8');fake.setText('QA text disguised as PNG','UTF-8')
            W.uploadFile(upload,bad.absolutePath)
            visible(x("//p[contains(@class,'banner-upload-error') and contains(normalize-space(.),'Định dạng không hỗ trợ')]"))
            assert value(field('URL hình ảnh'))==''
            assert !W.findWebElement(b('Lưu banner'),5).isEnabled()
            assert count(name)==0
            W.takeScreenshot()
            W.uploadFile(upload,fake.absolutePath)
            visible(x("//p[contains(@class,'banner-upload-error') and contains(normalize-space(.),'Nội dung tệp không phải ảnh hợp lệ')]"))
            assert !W.findWebElement(b('Lưu banner'),5).isEnabled()
            assert count(name)==0
            assert Long.parseLong(QaFixtures.sql("SELECT COUNT(*) FROM Banner;"))==before
            W.takeScreenshot()
            click(b('Hủy'));page();W.verifyElementNotPresent(card(name),2)
          }finally{bad.delete();fake.delete()}
          break
        case 5:
          seed(name);String id=bannerId(name);page();visible(card(name));click(buttonAt(name,5));type(field('Tiêu đề'),edited);type(field('Link nut chinh'),sale);saveBanner()
          verifyBanner(edited,'active',sale);W.verifyEqual(bannerId(edited),id);assert count(name)==0;break
        case 6:
          seed(edited,'active',sale);checkHome(edited,true,true);break
        case 7:
          seed(edited,'active',sale);checkHome(edited,true,false);page();visible(card(edited));click(buttonAt(edited,4));visible(x("//article[.//h3[normalize-space(.)='"+edited+"']]//span[contains(@class,'banner-status-badge inactive')]"));verifyBanner(edited,'inactive',sale);checkHome(edited,false);break
        case 8:
          seed(edited,'inactive',sale);page();visible(card(edited));click(buttonAt(edited,6));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa banner']"));W.waitForElementNotPresent(card(edited),25);page();W.verifyElementNotPresent(card(edited),2);assert count(edited)==0;checkHome(edited,false);break
        default: assert false:'Unknown TS12 case'
      }
      W.takeScreenshot()
    }finally{try{cleanup(name);cleanup(edited)}finally{W.closeBrowser()}}
  }
}
