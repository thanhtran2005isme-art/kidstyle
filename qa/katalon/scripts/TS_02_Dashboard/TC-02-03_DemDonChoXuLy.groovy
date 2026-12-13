import kidstyle.qa.QaFixtures
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.model.FailureHandling as FH
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.testobject.ConditionType

def base = 'http://localhost:5173'
def obj = { String name -> findTestObject('TS_02_Dashboard/' + name) }
def xp = { String name, String xpath ->
    def t = new TestObject(name)
    t.addProperty('xpath', ConditionType.EQUALS, xpath)
    return t
}
def getNumber = { TestObject t ->
    WebUI.waitForElementVisible(t, 15)
    WebUI.verifyElementVisible(t)
    String value = WebUI.getText(t).replaceAll('[^0-9]', '')
    assert value : 'Expected numeric value: ' + t.getObjectId()
    return Long.parseLong(value)
}
def heading = { String title ->
    def t = xp('heading', "//h1[normalize-space(.)='" + title + "']")
    WebUI.waitForElementVisible(t, 15)
    WebUI.verifyElementVisible(t)
}
def dashboard = {
    WebUI.navigateToUrl(base + '/admin/dashboard')
    heading('Tổng quan cửa hàng')
    WebUI.waitForElementVisible(obj('card_Products'), 20)
    WebUI.verifyElementVisible(obj('card_Products'))
}
def login = {
    System.setProperty('kidstyle.qa.keepAdminBrowser', 'true')
    try {
        WebUI.callTestCase(findTestCase('TS_01_Admin_Login/TC-01-01_DangNhapHopLe'), [:], FH.STOP_ON_FAILURE)
    } finally {
        System.clearProperty('kidstyle.qa.keepAdminBrowser')
    }
    WebUI.maximizeWindow()
    WebUI.waitForElementVisible(obj('card_Products'), 20)
    WebUI.verifyElementVisible(obj('card_Products'))
}

def orderRow = { String code ->
    xp('qa_order_row', "//tr[.//span[contains(@class,'order-id') and normalize-space(.)='#" + code + "']]")
}
def selectOrderStatus = { String code, String status ->
    def sel = xp('status_select', "//tr[.//span[contains(@class,'order-id') and normalize-space(.)='#" + code + "']]//select[contains(@class,'status-select')]")
    WebUI.waitForElementVisible(sel, 15)
    WebUI.selectOptionByValue(sel, status, false)
    def badge = xp('status_badge', "//tr[.//span[contains(@class,'order-id') and normalize-space(.)='#" + code + "']]//span[contains(@class,'status-badge') and contains(concat(' ',normalize-space(@class),' '),' " + status + " ')]")
    WebUI.waitForElementVisible(badge, 20)
    WebUI.verifyElementVisible(badge)
}

try {
    login()
    long baselinePending = getNumber(obj('card_Pending'))
    def fx = QaFixtures.dashboardOrder()
    String qaOrderCode = fx.code
    dashboard()
    long actual = getNumber(obj('card_Pending'))
    WebUI.verifyEqual(actual, ((Number)baselinePending).longValue() + 1L)
    WebUI.click(obj('card_Pending'))
    heading('Quản lý đơn hàng')
    WebUI.verifyMatch(WebUI.getUrl(), '.*/admin/orders(?:[?#].*)?$', true)
    WebUI.waitForElementVisible(orderRow(qaOrderCode.toString()), 20)
    WebUI.verifyElementVisible(orderRow(qaOrderCode.toString()))
    WebUI.verifyEqual(getNumber(obj('lbl_PendingTotal')), actual)
    def badge = xp('pending_row', "//tr[.//span[normalize-space(.)='#" + qaOrderCode + "']]//span[contains(@class,'status-badge pending')]")
    WebUI.verifyElementVisible(badge)
    WebUI.comment('Pending baseline=' + baselinePending + ', actual=' + actual + ', order=' + qaOrderCode)
    selectOrderStatus(qaOrderCode,'cancelled')
} finally {
    if (com.kms.katalon.core.webui.driver.DriverFactory.getWebDriver() != null) WebUI.closeBrowser()
}
