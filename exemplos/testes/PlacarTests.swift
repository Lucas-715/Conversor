import XCTest

final class PlacarTests: XCTestCase {
    func testPartida() {
        let app = XCUIApplication()
        app.launch()
        func verificar(_ pontos: String) {
            XCTAssertTrue(app.staticTexts[pontos].waitForExistence(timeout: 15), app.debugDescription)
            print("Placar confirmado: \(pontos)")
        }
        verificar("0 × 0")
        app.buttons["Time A"].tap()
        app.buttons["Time A"].tap()
        verificar("2 × 0")
        app.buttons["Time B"].tap()
        verificar("2 × 1")
        app.buttons["Zerar"].tap()
        verificar("0 × 0")
    }
}
