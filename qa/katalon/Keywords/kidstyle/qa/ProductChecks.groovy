package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

class ProductChecks {
    final String base='http://localhost:5173'
    final String sku='QA-FX-TS03-'+QaFixtures.tag()
    TestObject o(String n){findTestObject('TS_03_Products/'+n)}
    TestObject x(String s){def t=new TestObject('xpath_'+Integer.toHexString(s.hashCode()));t.addProperty('xpath',ConditionType.EQUALS,s);t}
    TestObject css(String s){def t=new TestObject('css_'+Integer.toHexString(s.hashCode()));t.setSelectorMethod(com.kms.katalon.core.testobject.SelectorMethod.CSS);t.setSelectorValue(com.kms.katalon.core.testobject.SelectorMethod.CSS,s);t}
    void visible(TestObject t){W.waitForElementVisible(t,20);W.verifyElementVisible(t)}
    void click(TestObject t){W.waitForElementClickable(t,20);W.click(t)}
    void type(TestObject t,String v){visible(t);W.setText(t,v)}
    String value(TestObject t){W.getAttribute(t,'value')}
    long num(TestObject t){visible(t);Long.parseLong(W.getText(t).replaceAll('[^0-9]',''))}
    void list(){W.navigateToUrl(base+'/admin/products');visible(o('txt_Search'));visible(o('tbl_Rows'));assert num(o('lbl_Total'))>=12}
    void search(String q){if(q){type(o('txt_Search'),q)}else{click(css('.products-inline-clear'));W.verifyEqual(value(o('txt_Search')),'')}}
    TestObject row(String key){x("//table[contains(@class,'products-data-table')]//tbody/tr[.//span[normalize-space(.)='SKU: "+key+"']]")}
    void found(String key){visible(row(key))}
    void missing(String key){W.verifyElementNotPresent(row(key),2);visible(o('lbl_Empty'))}
    List rows(){W.findWebElements(o('tbl_Rows'),5)}
    List filteredCatalog(){
      List result=[]
      def next=css('.products-list-footer .pagination button:last-child')
      for(int page=1;page<=100;page++){
        visible(o('tbl_Rows'))
        result.addAll(rows().collect{[text:it.text,status:it.findElement(org.openqa.selenium.By.cssSelector('.status-badge')).getAttribute('class')]})
        if(!W.findWebElement(next,5).isEnabled())return result
        click(next);visible(x("//div[contains(@class,'products-list-footer')]//button[contains(@class,'active') and normalize-space(.)='"+(page+1)+"']"))
      }
      assert false:'Catalog pagination exceeded 100 pages'
    }
    void one(String key,String name,long price){found(key);W.verifyEqual(rows().size(),1);W.verifyElementText(x("//tr[.//span[normalize-space(.)='SKU: "+key+"']]//strong[contains(@class,'product-name-cell')]"),name);W.verifyEqual(num(x("//tr[.//span[normalize-space(.)='SKU: "+key+"']]//div[contains(@class,'product-price-stack')]/strong")),price)}
    void add(){list();click(o('lnk_Add'));visible(o('txt_Name'))}
    void chip(String kind,String v,boolean selected=true){def t=x("//button[contains(@class,'builder-"+kind+"-chip') and normalize-space(.)='"+v+"']");visible(t);if(W.getAttribute(t,'class').split(' ').contains('active')!=selected)click(t)}
    void category(String label){W.waitForElementPresent(x("//div[label[normalize-space(.)='Danh mục chính']]/select//option[normalize-space(.)='"+label+"']"),20);W.selectOptionByLabel(o('sel_MainCategory'),label,false)}
    void age(){W.waitForElementPresent(x("//div[label[normalize-space(.)='Độ tuổi']]/select/option[@value!='']"),20);W.selectOptionByIndex(o('sel_Age'),1)}
    void upload(boolean valid=true){File f=File.createTempFile('kidstyle-ts03-',valid?'.png':'.txt');try{if(valid){def im=new BufferedImage(80,80,BufferedImage.TYPE_INT_RGB);def g=im.createGraphics();g.setColor(java.awt.Color.PINK);g.fillRect(0,0,80,80);g.dispose();ImageIO.write(im,'png',f)}else{f.setText('KidStyle harmless QA file','UTF-8')}
        W.uploadFile(o('file_Image'),f.absolutePath)
        if(valid)visible(x("//article[contains(@class,'builder-gallery-card')]//img[starts-with(@src,'data:image/png')]"))
    }finally{f.delete()}}
    void imageUrl(){click(x("//button[contains(@class,'builder-tab') and normalize-space(.)='Thêm URL']"));type(css("input[placeholder='https://example.com/product-image.jpg']"),base+'/images/qa/shirt.svg');click(css('.builder-url-row .builder-inline-btn'));visible(css('.builder-gallery-card.cover img'))}
    void form(String key,String name='Áo QA',String price='100000',boolean cat=true){add();if(name)type(o('txt_Name'),name);type(o('txt_SKU'),key);type(o('txt_Price'),price);if(cat)category('Áo bé trai');age();chip('size','110');chip('color','Trắng');imageUrl()}
    void save(){click(o('btn_Save'));if(!W.waitForElementVisible(o('txt_Search'),15,FH.OPTIONAL)){if(W.verifyElementPresent(o('lbl_Error'),1,FH.OPTIONAL)) W.comment('Save error: '+W.getText(o('lbl_Error')));assert false:'Product save did not return to catalog'};visible(o('txt_Search'));visible(o('tbl_Rows'))}
    void edit(String key=sku){list();search(key);found(key);click(x("//tr[.//span[normalize-space(.)='SKU: "+key+"']]//button[contains(@class,'btn-edit')]"));visible(o('txt_SKU'));W.waitForElementPresent(x("//input[@placeholder and @value='"+key+"']"),20);W.verifyEqual(value(o('txt_SKU')),key)}
    String editId(){def id=W.getUrl().tokenize('/').last();assert id==~ /[0-9]+/;id}
    void status(String label){click(x("//button[contains(@class,'builder-status-card') and .//*[normalize-space(.)='"+label+"']]"))}
    void reject(String key,String error){click(o('btn_Save'));visible(o('lbl_Error'));assert W.getText(o('lbl_Error')).toLowerCase().contains(error.toLowerCase());W.verifyMatch(W.getUrl(),'.*/admin/products/add$',true);list();search(key);missing(key)}
    void deleteRow(String key){list();search(key);found(key);click(x("//tr[.//span[normalize-space(.)='SKU: "+key+"']]//button[contains(@class,'btn-delete')]"));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa sản phẩm']"));W.waitForElementNotPresent(row(key),20);missing(key)}
    void customer(String id,String name,long price){W.navigateToUrl(base+'/product/'+id);visible(css('.pd-name'));W.verifyElementText(css('.pd-name'),name);W.verifyEqual(num(css('.pd-price')),price)}
    void absentCustomer(String id){W.navigateToUrl(base+'/product/'+id);visible(x("//h2[normalize-space(.)='Không tìm thấy sản phẩm']"))}
    @Keyword
    void run(int tc){
      System.setProperty('kidstyle.qa.keepAdminBrowser','true')
      try{W.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'),[:],FH.STOP_ON_FAILURE)}finally{System.clearProperty('kidstyle.qa.keepAdminBrowser')}
      Map fixture=null
      try{
        W.maximizeWindow()
        if(tc in 13..20){fixture=QaFixtures.product(sku,tc==13?'Áo QA':'Áo QA sửa',0,tc>=16?120000:100000,'active',['110'],'ao-be-trai',tc>=16?90000:null)}
        switch(tc){
          case 1: list();search('QA-KS-001');one('QA-KS-001','Áo thun cotton bé trai',129000);break
          case 2: list();search('Áo polo');one('QA-KS-002','Áo polo bé trai',189000);assert rows().every{it.text.contains('Áo polo')};break
          case 3: list();search('QA-KS-012');one('QA-KS-012','Giày vải trẻ em',199000);break
          case 4: list();long total=num(o('lbl_Total'));search('QA-NOT-FOUND-999');visible(o('lbl_Empty'));W.verifyElementText(o('lbl_Empty'),'Không có sản phẩm nào khớp');search('');visible(o('tbl_Rows'));W.verifyEqual(num(o('lbl_Total')),total);assert rows().size()>0;break
          case 5:
            String other='QA-FX-TS03-FILTER-'+QaFixtures.tag()
            fixture=QaFixtures.product(other,'QA TS03 uncategorized draft',0,100000,'draft');QaFixtures.sql("UPDATE SanPham SET DanhMucId=NULL,DanhMuc='',DanhMucPhu=NULL WHERE Id="+fixture.id+" AND MaSanPham="+QaFixtures.q(other)+";")
            list();long total=num(o('lbl_Total'))
            try{
              W.selectOptionByLabel(o('sel_Category'),'Áo bé trai',false)
              def matches=filteredCatalog();assert matches.any{it.text.contains('SKU: QA-KS-001')} && matches.any{it.text.contains('SKU: QA-KS-002')}
              assert matches.every{it.text.contains('Áo bé trai') && !it.text.contains('SKU: '+other)}
              assert matches.size()>=2
              W.selectOptionByValue(o('sel_Category'),'all',false)
              W.verifyEqual(num(o('lbl_Total')),total)
              search(other);found(other)
            }finally{QaFixtures.removeProduct(fixture)}
            break
          case 6:
            String draft='QA-FX-TS03-DRAFT-'+QaFixtures.tag()
            fixture=QaFixtures.product(draft,'QA TS03 draft',0,100000,'draft');list();search(draft);found(draft);search('');W.selectOptionByValue(o('sel_Status'),'draft',false);def drafts=filteredCatalog();assert drafts.any{it.text.contains('SKU: '+draft)};assert drafts.every{it.status.split(' ').contains('draft')}
            W.selectOptionByValue(o('sel_Status'),'active',false);def active=filteredCatalog();assert active.every{it.status.split(' ').contains('active') && !it.text.contains('SKU: '+draft)};break
          case 7: form(sku);save();search(sku);one(sku,'Áo QA',100000);edit();W.verifyEqual(value(o('txt_Name')),'Áo QA');W.verifyEqual(value(o('txt_Price')),'100000');visible(x("//button[contains(@class,'builder-size-chip active') and normalize-space(.)='110']"));visible(x("//button[contains(@class,'builder-color-chip active') and normalize-space(.)='Trắng']"));break
          case 8: form('QA-TS03-NONAME','');reject('QA-TS03-NONAME','tên sản phẩm');break
          case 9: form('QA-TS03-NOCAT','QA thiếu danh mục','100000',false);reject('QA-TS03-NOCAT','danh mục');break
          case 10: form('QA-TS03-NEG','QA giá âm','-1000');reject('QA-TS03-NEG','giá gốc phải lớn hơn 0');break
          case 11: form('QA-TS03-ZERO','QA giá 0','0');reject('QA-TS03-ZERO','giá gốc phải lớn hơn 0');break
          case 12:
            form('QA-KS-001','QA mã trùng');click(o('btn_Save'));visible(o('lbl_Error'));assert W.getText(o('lbl_Error')).toLowerCase().contains('tồn tại');W.verifyMatch(W.getUrl(),'.*/admin/products/add$',true);list();search('QA-KS-001');one('QA-KS-001','Áo thun cotton bé trai',129000);search('QA mã trùng');visible(o('lbl_Empty'));break
          case 13:
            edit();String id=editId();type(o('txt_Name'),'Áo QA sửa');type(css("textarea[placeholder='Mô tả chi tiết cho trang sản phẩm.']"),'Mô tả QA đã cập nhật');save();search(sku);one(sku,'Áo QA sửa',100000);edit();W.verifyEqual(editId(),id);assert value(css("textarea[placeholder='Mô tả chi tiết cho trang sản phẩm.']")).contains('Mô tả QA đã cập nhật');break
          case 14: edit();String id=editId();type(o('txt_Price'),'119000');save();search(sku);one(sku,'Áo QA sửa',119000);customer(id,'Áo QA sửa',119000);break
          case 15: edit();String id=editId();type(o('txt_Price'),'120000');type(o('txt_Sale'),'90000');save();search(sku);one(sku,'Áo QA sửa',90000);customer(id,'Áo QA sửa',90000);visible(x("//div[contains(@class,'pd-price-row')]//*[contains(normalize-space(.),'120.000')]"));break
          case 16:
            edit();chip('size','100');chip('size','110');chip('color','Trắng');chip('color','Hồng');save();edit();def sizes=W.findWebElements(css('.builder-size-chip.active'),10).collect{it.text};def colors=W.findWebElements(css('.builder-color-chip.active'),10).collect{it.text};W.verifyEqual(sizes.toSet(),['100','110'].toSet());W.verifyEqual(colors.toSet(),['Trắng','Hồng'].toSet());def variants=W.findWebElements(css('.builder-variant-chip strong'),10).collect{it.text};W.verifyEqual(variants.toSet(),['100 / Trắng','100 / Hồng','110 / Trắng','110 / Hồng'].toSet());W.verifyEqual(variants.size(),4);break
          case 17:
            edit();String id=editId();upload(true);def cards=W.findWebElements(css('.builder-gallery-card'),10);assert cards.size()>=2;click(x("(//article[contains(@class,'builder-gallery-card')])[last()]//button[contains(@class,'builder-gallery-action')]"));def cover=css('.builder-gallery-card.cover img');visible(cover);String src=W.getAttribute(cover,'src');assert src.startsWith('data:image/png');save();edit();visible(cover);W.verifyEqual(W.getAttribute(cover,'src'),src);customer(id,'Áo QA sửa',90000);assert W.executeJavaScript("return Array.from(document.querySelectorAll('.pd-gallery img')).some(i=>i.src.startsWith('data:image/png') && i.complete && i.naturalWidth>0)",[]);break
          case 18:
            edit();def cover=css('.builder-gallery-card.cover img');visible(cover);String src=W.getAttribute(cover,'src');int count=W.findWebElements(css('.builder-gallery-card'),5).size();upload(false);visible(o('lbl_Error'));assert W.getText(o('lbl_Error')).contains('không phải là hình ảnh hợp lệ');W.verifyEqual(W.getAttribute(cover,'src'),src);W.verifyEqual(W.findWebElements(css('.builder-gallery-card'),5).size(),count);break
          case 19:
            edit();String id=editId();status('Bản nháp');save();search(sku);found(sku);visible(x("//tr[.//span[normalize-space(.)='SKU: "+sku+"']]//span[contains(@class,'status-badge draft')]"));absentCustomer(id);edit();status('Đang bán');save();customer(id,'Áo QA sửa',90000);break
          case 20:
            edit();String id=editId();deleteRow(sku);absentCustomer(id);list();search('QA-KS-001');one('QA-KS-001','Áo thun cotton bé trai',129000);break
          default: assert false:'Unknown case'
        }
      }finally{try{if(tc==7){String id=QaFixtures.sql("SELECT Id FROM SanPham WHERE MaSanPham="+QaFixtures.q(sku)+";");if(id==~ /[1-9][0-9]*/)fixture=[key:sku,id:id]};QaFixtures.removeProduct(fixture)}finally{W.closeBrowser()}}
    }
}
