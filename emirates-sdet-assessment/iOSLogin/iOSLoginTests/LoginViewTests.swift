import XCTest
import SwiftUI
@testable import iOSLogin

final class LoginViewTests: XCTestCase {

    func testOfflineMessage() {
        let viewModel = LoginViewModel()
        viewModel.toggleOffline(true)
        XCTAssertTrue(viewModel.state.isOffline)
    }
}
