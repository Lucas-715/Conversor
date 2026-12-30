import SwiftUI
import Shared

struct RootView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        BridgeKt.rootController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}

@main
struct MobileApp: App {
    var body: some Scene {
        WindowGroup { RootView().ignoresSafeArea() }
    }
}
