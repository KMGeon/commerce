package im.geon.domain.example

interface ExampleRepository {
    fun find(id: Long): ExampleModel?
}
