import SwiftUI
import UIKit
import MaluBifrost

@main
struct MaluBifrostApp: App {
    var body: some Scene {
        WindowGroup {
            ComposeHostView()
        }
    }
}

private struct ComposeHostView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        IosEntryPoint.shared.mainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
