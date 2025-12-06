import SwiftUI

struct LoginView: View {
    @StateObject private var viewModel = LoginViewModel()

    var body: some View {
        VStack(spacing: 16) {
            if viewModel.state.isOffline {
                Text("Offline Mode: Cannot login").foregroundColor(.red)
            }

            TextField("Username", text: $viewModel.state.username)
                .textFieldStyle(RoundedBorderTextFieldStyle())

            SecureField("Password", text: $viewModel.state.password)
                .textFieldStyle(RoundedBorderTextFieldStyle())

            Button(action: {
                viewModel.login() {}
            }, label: {
                Text(viewModel.state.isLocked ? "Locked" : "Login")
            })
            .disabled(!viewModel.state.isButtonEnabled || viewModel.state.isLocked)

            if let error = viewModel.state.errorMessage {
                Text(error).foregroundColor(.red)
            }

            if viewModel.state.failureCount > 0 {
                Text("Failures: \(viewModel.state.failureCount)")
            }

            if let token = viewModel.state.token {
                Text("Token: \(token)")
            }
        }
        .padding()
    }
}
