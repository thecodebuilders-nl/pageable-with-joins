package nl.thecodebuilders.pwj.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "PARENT")
class ParentEntity(
    @Id
    val id: Long = 0,

    val name: String,

    @OneToMany
    @JoinColumn(name = "PARENT_ID", referencedColumnName = "ID")
    val children: List<ChildEntity> = emptyList()
) {

    override fun toString(): String = "ParentEntity(id=$id, name=$name, children=$children)"

}