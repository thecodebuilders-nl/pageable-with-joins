package nl.thecodebuilders.pwj.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "CHILD")
class ChildEntity(
    @Id
    val id: Long = 0,

    val age: Long
) {

    override fun toString(): String = "ChildEntity(id=$id, age=$age)"

}