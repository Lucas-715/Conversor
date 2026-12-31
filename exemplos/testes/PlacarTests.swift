import XCTest

final class PlacarTests: XCTestCase {
    func testPartida() {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.wait(for: .runningForeground, timeout: 60), "O placar não chegou ao primeiro plano")
        func verificar(_ pontos: String) {
            XCTAssertTrue(app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", pontos)).firstMatch.waitForExistence(timeout: 30), app.debugDescription)
            print("Placar confirmado: \(pontos)")
        }
        verificar("0 × 0")
        func tocar(_ titulo: String) {
            let botao = app.descendants(matching: .any).matching(NSPredicate(format: "label == %@", titulo)).firstMatch
            XCTAssertTrue(botao.waitForExistence(timeout: 15), app.debugDescription)
            botao.tap()
        }
        tocar("Time A")
        tocar("Time A")
        verificar("2 × 0")
        tocar("Time B")
        verificar("2 × 1")
        tocar("Zerar")
        verificar("0 × 0")
    }
}
