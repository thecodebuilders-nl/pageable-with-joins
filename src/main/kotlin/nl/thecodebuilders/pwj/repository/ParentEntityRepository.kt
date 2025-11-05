package nl.thecodebuilders.pwj.repository

import nl.thecodebuilders.pwj.entity.ParentEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.Repository

interface ParentEntityRepository : JpaSpecificationExecutor<ParentEntity>, Repository<ParentEntity, Long> {

    @Query("SELECT p FROM ParentEntity p JOIN FETCH p.children c WHERE c.age >= 18")
    fun joinFetch(pageable: Pageable): Page<ParentEntity>

    @Query("SELECT p FROM ParentEntity p JOIN p.children c WHERE c.age >= 18")
    fun joinWithoutDistinct(pageable: Pageable): Page<ParentEntity>

    @Query("SELECT DISTINCT p FROM ParentEntity p JOIN p.children c WHERE c.age >= 18")
    fun joinWithDistinct(pageable: Pageable): Page<ParentEntity>

    @Query(
        """
            SELECT p FROM ParentEntity p WHERE EXISTS (
                SELECT 1 FROM ParentEntity p2 JOIN p2.children c WHERE p2.id = p.id AND c.age >= 18
            )
        """
    )
    fun existsSubquery(pageable: Pageable): Page<ParentEntity>

}