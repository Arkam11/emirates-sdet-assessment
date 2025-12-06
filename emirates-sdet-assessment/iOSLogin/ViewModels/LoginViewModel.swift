import Foundation
import Combine

class LoginViewModel: ObservableObject {
    @Published var state = LoginState()
    private let authService = AuthService()
    private let networkMonitor = NetworkMonitor()
    private var cancellables = Set<AnyCancellable>()

    init() {
        networkMonitor.$isOffline.assign(to: \.state.isOffline, on: self).store(in: &cancellables)
    }

    func onUsernameChanged(_ username: String) {
        state.username = username
        updateButtonState()
    }

    func onPasswordChanged(_ password: String) {
        state.password = password
        updateButtonState()
    }

    private func updateButtonState() {
        state.isButtonEnabled = !state.username.isEmpty && !state.password.isEmpty
    }

    func login(completion: @escaping () -> Void) {
        guard !state.isLocked else { return }

        authService.login(username: state.username, password: state.password, isOffline: state.isOffline) { result in
            DispatchQueue.main.async {
                switch result {
                case .success(let token):
                    self.state.token = token
                    self.state.errorMessage = nil
                    completion()
                case .failure(let error):
                    self.state.failureCount += 1
                    self.state.isLocked = self.state.failureCount >= 3
                    self.state.errorMessage = error.localizedDescription
                }
            }
        }
    }

    func toggleOffline(_ offline: Bool) {
        networkMonitor.isOffline = offline
    }
}
