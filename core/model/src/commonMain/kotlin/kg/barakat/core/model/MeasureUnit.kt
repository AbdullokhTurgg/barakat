package kg.barakat.core.model

enum class MeasureUnit(val base: BaseUnit, val baseFactor: Long) {
    Kilogram(BaseUnit.Gram, 1_000),
    Gram(BaseUnit.Gram, 1),
    Liter(BaseUnit.Milliliter, 1_000),
    Milliliter(BaseUnit.Milliliter, 1),
    Piece(BaseUnit.Piece, 1),
}
