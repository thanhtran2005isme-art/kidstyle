package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.Keys

class DetailChecks extends CatalogChecks {
  long seedId(String key){Long.parseLong(sql("SELECT Id FROM SanPham WHERE MaSanPham="+q(key)+" AND TrangThai='active';"))}
  TestObject color(String name){x("//button[contains(@class,'pd-color-swatch') and normalize-space(.)='"+name+"']")}
  TestObject size(String name){x("//button[contains(@class,'pd-size-btn') and normalize-space(.)='"+name+"']")}
  TestObject selectedColor(String name){x("//button[contains(@class,'pd-color-swatch') and contains(@class,'active') and normalize-space(.)='"+name+"']")}
  TestObject selectedSize(String name){x("//button[contains(@class,'pd-size-btn') and contains(@class,'active') and normalize-space(.)='"+name+"']")}
  TestObject qty(){css(".pd-qty input[aria-label='Số lượng']")}
  long available(long id,String s,String c){Long.parseLong(sql("SELECT GREATEST(0,SoLuong-SoLuongDaGiu) FROM TonKhoBienThe WHERE SanPhamId="+id+" AND KichCo="+q(s)+" AND MauSac="+q(c)+";"))}
  void detail(long id){
    go('/product/'+id,css('.pd-name'))
    visible(css(".pd-size-options[aria-busy='false']"))
    W.verifyEqual(W.getText(css('.pd-meta-tags strong')),sql("SELECT MaSanPham FROM SanPham WHERE Id="+id+";"))
  }
  void chooseColor(String c){click(color(c));visible(selectedColor(c));visible(x("//div[contains(@class,'pd-option-label')]//span[contains(@class,'selected') and normalize-space(.)='"+c+"']"))}
  void chooseSize(String s,long stock){
    assert stock>0
    visible(size(s));W.verifyEqual(W.getAttribute(size(s),'title'),'Còn '+stock+' cái')
    click(size(s));visible(selectedSize(s));visible(x("//div[contains(@class,'pd-option-label')]//span[contains(@class,'selected') and normalize-space(.)='"+s+"']"))
    visible(x("//div[contains(@class,'pd-size-stock') and contains(normalize-space(.),'Còn "+stock+" sản phẩm size "+s+"')]"))
    W.verifyEqual(W.getAttribute(qty(),'max'),stock.toString())
  }
  void unavailable(String s){
    visible(size(s));assert !W.findWebElement(size(s),5).isEnabled()
    W.verifyEqual(W.getAttribute(size(s),'title'),'Hết hàng')
    W.verifyElementNotPresent(selectedSize(s),1)
  }
  void imageOK(TestObject t){
    visible(t);W.scrollToElement(t,10)
    for(int i=0;i<12;i++){
      if(W.executeJavaScript("return arguments[0].complete && arguments[0].naturalWidth>0",[W.findWebElement(t,5)]))return
      W.delay(1)
    }
    assert false:'Image did not load'
  }
  long cartCount(Map a){Long.parseLong(sql("SELECT COUNT(*) FROM GioHang WHERE NguoiDungId="+a.id+";"))}
  void policy(String path){
    click(css(".pd-tab-content a[href='"+path+"']"));W.verifyEqual(W.getUrl(),base+path)
    visible(css('article h1'));assert W.getText(css('article')).length()>50;assert !W.getText(css('article h1')).contains('Không tìm thấy')
  }
  @Keyword
  void runDetail(int tc){
    QaFixtures.guard();Map a=null;long shirt=seedId('QA-KS-001');long shoes=seedId('QA-KS-012')
    W.openBrowser('');W.maximizeWindow()
    try{
      switch(tc){
        case 1:
          catalogPage();searchText('Áo thun cotton bé trai');waitPage(expected("p.TenSanPham="+q('Áo thun cotton bé trai')+" OR p.MoTaChiTiet LIKE "+q('%Áo thun cotton bé trai%')))
          click(css(".plp-grid .ivy-card-name[href='/product/"+shirt+"']"));visible(css('.pd-name'))
          W.verifyEqual(W.getText(css('.pd-name')),'Áo thun cotton bé trai');W.verifyEqual(W.getText(css('.pd-meta-tags strong')),'QA-KS-001');W.verifyEqual(num(css('.pd-price')),129000L)
          String desc=sql("SELECT MoTaChiTiet FROM SanPham WHERE Id="+shirt+";");assert W.getText(css('.pd-tab-content .pd-prose')).contains(desc);break
        case 2:
          detail(shirt);W.verifyEqual(num(css('.pd-price')),129000L);W.verifyEqual(num(css('.pd-old-price')),159000L);W.verifyEqual(W.getText(css('.pd-discount-badge')),'-19%');break
        case 3:
          detail(shirt);def main=css('.pd-main-image img');def thumb=css('.pd-thumb img');imageOK(main);imageOK(thumb)
          assert W.getAttribute(main,'src').endsWith('/images/qa/shirt.svg')
          click(css(".pd-thumb[aria-label='Ảnh 1']"));visible(css('.pd-thumb.active'));imageOK(main);W.verifyEqual(W.getAttribute(main,'src'),W.getAttribute(thumb,'src'));break
        case 4:
          detail(shirt);chooseColor('Xanh dương');W.verifyElementNotPresent(selectedColor('Trắng'),1);break
        case 5:
          assert available(shirt,'110','Trắng')==6L;detail(shirt);chooseColor('Trắng');chooseSize('110',6L);break
        case 6:
          a=QaFixtures.account(newAccount());loginQA(a);detail(shirt);chooseColor('Trắng');assert cartCount(a)==0
          visible(x("//div[contains(@class,'pd-option-label')]//span[contains(@class,'selected') and normalize-space(.)='Chưa chọn']"));click(css('.pd-actions .pd-add-cart'))
          visible(x("//*[not(*) and contains(normalize-space(.),'Vui lòng chọn size')]"));assert cartCount(a)==0;W.verifyEqual(W.getUrl(),base+'/product/'+shirt);break
        case 7:
          assert available(shoes,'30','Đen')==0L;assert available(shoes,'31','Đen')==0L;detail(shoes);chooseColor('Đen');unavailable('30');unavailable('31');break
        case 8:
          assert available(shoes,'30','Đen')==0L;assert available(shoes,'30','Hồng')==1L;detail(shoes);chooseColor('Đen');unavailable('30');chooseColor('Hồng');chooseSize('30',1L);break
        case 9:
          assert available(shoes,'29','Đen')==1L;detail(shoes);chooseColor('Đen');chooseSize('29',1L)
          def plus=x("//div[contains(@class,'pd-qty')]/button[normalize-space(.)='+']")
          assert !W.findWebElement(plus,5).isEnabled();W.verifyEqual(value(qty()),'1')
          W.sendKeys(qty(),Keys.chord(Keys.CONTROL,'a'));W.sendKeys(qty(),'2');W.verifyEqual(value(qty()),'1');W.verifyEqual(W.getAttribute(qty(),'max'),'1');assert !W.findWebElement(plus,5).isEnabled();break
        case 10:
          detail(shirt);click(css('.pd-option-label .helper-link'));visible(css(".pd-modal[role='dialog']"));visible(x("//table[contains(@class,'pd-size-table')]//td[normalize-space(.)='110']"))
          String content=W.getText(css('.pd-modal'));assert content.contains('bé');assert !content.contains('người mẫu mặc M');assert !W.verifyElementPresent(x("//table[contains(@class,'pd-size-table')]//td[normalize-space(.)='XXL']"),1,FH.OPTIONAL)
          W.takeScreenshot();click(css("button[aria-label='Đóng bảng size']"));W.waitForElementNotPresent(css('.pd-modal-overlay'),15);W.verifyElementNotPresent(css('.pd-modal-overlay'),1);break
        case 11:
          detail(shirt);click(x("//button[contains(@class,'pd-tab') and normalize-space(.)='Vận chuyển & Đổi trả']"));visible(css('.pd-tab-content .pd-prose'))
          String content=W.getText(css('.pd-tab-content'));assert content.contains('Phí giao hàng được tính tại bước thanh toán');assert !content.toLowerCase().contains('499');assert !(content =~ /(?:1900|1800)\s*\d+/)
          policy('/pages/shipping');detail(shirt);click(x("//button[contains(@class,'pd-tab') and normalize-space(.)='Vận chuyển & Đổi trả']"));policy('/pages/returns');break
        case 12:
          assert sql("SELECT COUNT(*) FROM SanPham WHERE Id=999999;")=='0'
          go('/product/999999',x("//h2[normalize-space(.)='Không tìm thấy sản phẩm']"));W.verifyElementNotPresent(css('.pd-name'),1)
          click(x("//a[@href='/products' and contains(normalize-space(.),'Quay về danh sách sản phẩm')]"));visible(css('.plp-total'));waitPage(expected());break
        default: assert false:'Unknown TS19'
      }
      W.takeScreenshot()
    }finally{
      try{if(a){assert a.email==~ /qa-order-[a-z0-9]+@kidstyle\.test/;sql("UPDATE NguoiDung SET TrangThai=0,RefreshToken=NULL,RefreshTokenExpiry=NULL WHERE Id="+a.id+" AND Email="+q(a.email)+" AND VaiTro='user';")}}finally{W.closeBrowser()}
    }
  }
}
