import XCTest
@testable import iOSLogin

final class LoginViewModelTests: XCTestCase {

    var viewModel: LoginViewModel!

    override func setUp() {
        super.setUp()
        viewModel = LoginViewModel()
    }

    func testLoginSuccess() {
        viewModel.onUsernameChanged("user")
        viewModel.onPasswordChanged("pass")

        let expectation = self.expectation(description: "Login success")
        viewModel.login {
            expectation.fulfill()
        }

        waitForExpectations(timeout: 1)
        XCTAssertEqual(viewModel.state.token, "TOKEN12345")
    }

    func testLoginFailureAndLockout() {
        viewModel.onUsernameChanged("wrong")
        viewModel.onPasswordChanged("wrong")
        for _ in 0..<3 {
            let expectation = self.expectation(description: "Login failure")
            viewModel.login {
                expectation.fulfill()
            }
            waitForExpectations(timeout: 1)
        }
        XCTAssertTrue(viewModel.state.isLocked)
    }
}
