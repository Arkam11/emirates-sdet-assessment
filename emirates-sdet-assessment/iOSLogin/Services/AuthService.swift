import Foundation

class AuthService {
    private let validUser = "user"
    private let validPass = "pass"
    private var savedToken: String?

    func login(username: String, password: String, isOffline: Bool, completion: @escaping (Result<String, Error>) -> Void) {
        if isOffline {
            completion(.failure(NSError(domain: "", code: -1, userInfo: [NSLocalizedDescriptionKey: "No network"])))
            return
        }
        DispatchQueue.global().asyncAfter(deadline: .now() + 0.2) {
            if username == self.validUser && password == self.validPass {
                let token = "TOKEN12345"
                self.savedToken = token
                completion(.success(token))
            } else {
                completion(.failure(NSError(domain: "", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid credentials"])))
            }
        }
    }

    func getSavedToken() -> String? {
        return savedToken
    }
}
