import XCTest

final class PlacarTests: XCTestCase {
    func testPartida() {
        continueAfterFailure = false
        let app = XCUIApplication()
        app.launch()
        XCTAssertTrue(app.wait(for: .runningForeground, timeout: 60), "PORTIFY:abertura:interrompido")

        let elementos = app.descendants(matching: .any)
        func verificar(_ etapa: String, _ pontos: String) {
            let esperado = elementos.matching(NSPredicate(format: "label == %@", pontos)).firstMatch
            if esperado.waitForExistence(timeout: 30) { return }
            guard app.state == .runningForeground else {
                XCTFail("PORTIFY:\(etapa):interrompido")
                return
            }
            let placar = elementos.matching(NSPredicate(format: "label MATCHES %@", "[0-9]+ × [0-9]+")).firstMatch
            guard placar.exists else {
                XCTFail("PORTIFY:\(etapa):ausente")
                return
            }
            XCTAssertTrue(placar.label == pontos, "PORTIFY:\(etapa):valor")
        }

        func tocar(_ etapa: String, _ titulo: String, _ pontos: String) {
            let botao = elementos.matching(NSPredicate(format: "label == %@", titulo)).firstMatch
            guard botao.waitForExistence(timeout: 15) else {
                XCTFail(app.state == .runningForeground ? "PORTIFY:\(etapa):botao" : "PORTIFY:\(etapa):interrompido")
                return
            }
            botao.tap()
            verificar(etapa, pontos)
        }

        verificar("inicial", "0 × 0")
        tocar("primeiro-toque", "Time A", "1 × 0")
        tocar("time-a", "Time A", "2 × 0")
        tocar("time-b", "Time B", "2 × 1")
        tocar("zerar", "Zerar", "0 × 0")
    }
}
