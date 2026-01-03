package im.geon.domain.example

import im.geon.domain.BaseEntity
import im.geon.support.error.CoreException
import im.geon.support.error.ErrorType
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "example")
class ExampleModel(
    name: String,
    description: String,
) : BaseEntity() {
    var name: String = name
        protected set

    var description: String = description
        protected set

    init {
        if (name.isBlank()) throw CoreException(ErrorType.BAD_REQUEST, "이름은 비어있을 수 없습니다.")
        if (description.isBlank()) throw CoreException(ErrorType.BAD_REQUEST, "설명은 비어있을 수 없습니다.")
    }

    fun update(newDescription: String) {
        if (newDescription.isBlank()) throw CoreException(ErrorType.BAD_REQUEST, "설명은 비어있을 수 없습니다.")
        this.description = newDescription
    }
}
