package kidstyle.qa
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as W
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import org.openqa.selenium.By

class ReviewChecks extends MarketingChecks {
  TestObject rs(){ph('Tim theo ten khach, sản phẩm, email, nội dung...')}
  TestObject card(String comment){x("//article[contains(@class,'review-card') and .//p[contains(@class,'review-comment') and normalize-space(.)='"+comment+"']]")}
  TestObject ra(String comment,String label){x("//article[contains(@class,'review-card') and .//p[contains(@class,'review-comment') and normalize-space(.)='"+comment+"']]//button[normalize-space(.)='"+label+"']")}
  void reviewsPage(){go('/admin/reviews',rs());visible(css('.reviews-list'))}
  void findReview(String comment){reviewsPage();type(rs(),comment)}
  void verifyReview(Map a,Map p,Map rv,String state){
    findReview(rv.comment);visible(card(rv.comment))
    def el=W.findWebElement(card(rv.comment),5)
    assert el.getAttribute('class').split(' ').contains(state)
    W.verifyEqual(el.findElement(By.cssSelector('.review-card-user h3')).text,a.name)
    assert el.findElement(By.cssSelector('.review-card-meta')).text.contains(a.email)
    W.verifyEqual(el.findElement(By.cssSelector('.review-product-card strong')).text,p.name)
    W.verifyEqual(el.findElement(By.cssSelector('.review-rating-row strong')).text,rv.rating+'/5')
    W.verifyEqual(el.findElement(By.cssSelector('.review-comment')).text,rv.comment)
  }
  Map makeReview(Map a,Map p,int rating,String comment){
    Map order=checkout(a,p.id,p.name);advance(order.code,'completed');checkCustomerOrder(order.code,'completed')
    def row=x("//div[contains(@class,'order-card') and .//span[contains(@class,'order-id') and normalize-space(.)='#"+order.code+"']]")
    click(x("//div[contains(@class,'order-card') and .//span[contains(@class,'order-id') and normalize-space(.)='#"+order.code+"']]//button[normalize-space(.)='Chi tiết']"))
    visible(css('.btn-review'));click(css('.btn-review'));visible(css('.review-modal'))
    click(x("//div[contains(@class,'star-rating-input')]/button["+rating+"]"))
    assert W.findWebElements(css('.star-rating-input button.active'),5).size()==rating
    type(css('.review-modal textarea'),comment);click(css('.btn-submit-review'))
    W.waitForElementNotPresent(css('.review-modal'),60);W.verifyElementNotPresent(css('.review-modal'),2)
    Map rv=[comment:comment,rating:rating,order:order.code]
    verifyReview(a,p,rv,'pending');return rv
  }
  void moderate(Map a,Map p,Map rv,String state){
    findReview(rv.comment);visible(card(rv.comment));click(ra(rv.comment,state=='approved'?'Duyệt':'Từ chối'))
    visible(x("//article[contains(@class,'review-card "+state+"') and .//p[contains(@class,'review-comment') and normalize-space(.)='"+rv.comment+"']]"))
    verifyReview(a,p,rv,state)
  }
  void productReviews(Map p){
    W.navigateToUrl(base+'/product/'+p.id);visible(css('.pd-name'));W.verifyEqual(W.getText(css('.pd-name')),p.name)
    click(css('.pd-rating-link'));visible(css('.pd-reviews-summary'))
  }
  TestObject publicReview(String comment){x("//div[contains(@class,'pd-review') and .//div[@class='pd-review-content' and normalize-space(.)='"+comment+"'] and contains(concat(' ',normalize-space(@class),' '),' pd-review ')]")}
  void assertPublic(Map a,Map p,Map rv,boolean shown){
    productReviews(p)
    if(shown){
      visible(publicReview(rv.comment));def el=W.findWebElement(publicReview(rv.comment),5)
      W.verifyEqual(el.findElement(By.cssSelector('.pd-review-author')).text,a.name)
      W.verifyEqual(el.findElement(By.cssSelector('.pd-review-content')).text,rv.comment)
    }else W.verifyElementNotPresent(publicReview(rv.comment),3)
    W.takeScreenshot()
  }
  void ratingSummary(Map p,int count,String average){
    productReviews(p)
    W.verifyEqual(num(css('.pd-rating-big .total')),count as long)
    W.verifyEqual(W.getText(css('.pd-rating-big .num')),average)
    W.verifyEqual(W.getText(css('.pd-rating-row > span:nth-child(2) strong')),average)
  }
  void deleteReview(String comment){
    assert comment.startsWith('QA-TS11-')
    findReview(comment);if(W.verifyElementPresent(card(comment),2,FH.OPTIONAL)){
      click(ra(comment,'Xóa'));click(x("//div[@role='dialog']//button[normalize-space(.)='Xóa đánh giá']"))
      W.waitForElementNotPresent(card(comment),60);findReview(comment);W.verifyElementNotPresent(card(comment),2)
    }
  }
  @Keyword
  void runReview(int tc){
    adminLogin()
    Map p=null;Map a=null;List comments=[]
    String prefix='QA-TS11-'+nonce()+'-'
    try{
      p=prepareProduct();a=QaFixtures.account(newAccount())
      String one=prefix+'A Đánh giá chất lượng áo QA'
      comments.add(one);Map first=QaFixtures.review(a,p,5,one,tc in [5,6]?'approved':'pending')
      switch(tc){
        case 1: verifyReview(a,p,first,'pending');assertPublic(a,p,first,false);break
        case 2:
          String two=prefix+'B Đánh giá QA';String three=prefix+'C Đánh giá QA';comments.add(two);comments.add(three)
          Map second=QaFixtures.review(a,p,3,two,'approved');Map third=QaFixtures.review(a,p,1,three,'rejected')
          reviewsPage();type(rs(),prefix)
          [['pending',one],['approved',two],['rejected',three]].each{ v->
            W.selectOptionByValue(css('.reviews-filters select:nth-of-type(1)'),v[0],false);visible(card(v[1]))
            def cards=W.findWebElements(css('.reviews-list .review-card'),5)
            assert cards.size()==1;assert cards.every{it.getAttribute('class').split(' ').contains(v[0])}
          };break
        case 3:
          assertPublic(a,p,first,false);moderate(a,p,first,'approved');assertPublic(a,p,first,true);ratingSummary(p,1,'5.0');break
        case 4:
          moderate(a,p,first,'rejected');assertPublic(a,p,first,false);ratingSummary(p,0,'0.0');break
        case 5:
          findReview(one);click(ra(one,'Chi tiết'));visible(css('.reviews-modal'))
          String reply='Phản hồi QA '+prefix
          type(css('.reviews-modal textarea'),reply);click(b('Lưu phản hồi'));visible(x("//article[contains(@class,'review-card') and .//p[normalize-space(.)='"+one+"']]//div[contains(@class,'review-admin-reply')]/p[normalize-space(.)='"+reply+"']"))
          findReview(one);click(ra(one,'Chi tiết'));W.verifyEqual(value(css('.reviews-modal textarea')),reply)
          assertPublic(a,p,first,true);assert W.getText(css('.pd-review-reply')).contains(reply);break
        case 6:
          String two=prefix+'B Đánh giá QA';comments.add(two);Map second=QaFixtures.review(a,p,3,two,'approved')
          ratingSummary(p,2,'4.0')
          deleteReview(one);assertPublic(a,p,first,false);assertPublic(a,p,second,true);ratingSummary(p,1,'3.0');break
        default: assert false:'Unknown TS11 case'
      }
      W.takeScreenshot()
    }finally{
      try{
        comments.each{QaFixtures.removeReview(p,it)}
        QaFixtures.hide(p)
      }finally{W.closeBrowser()}
    }
  }
}
