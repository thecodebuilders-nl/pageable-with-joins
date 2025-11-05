package nl.thecodebuilders.pwj.repository

import net.ttddyy.dsproxy.QueryCountHolder
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder
import nl.thecodebuilders.pwj.entity.ChildEntity
import nl.thecodebuilders.pwj.entity.ParentEntity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.test.context.jdbc.Sql
import javax.sql.DataSource

@DataJpaTest
@Import(ParentEntityRepositoryTest.ProxyDataSourceBeanPostProcessor::class)
@Sql("/TestData.sql")
class ParentEntityRepositoryTest {

    @Autowired
    private lateinit var parentEntityRepository: ParentEntityRepository

    @BeforeEach
    fun setUp() {
        QueryCountHolder.clear()
    }

    /**
     * Performs a query without the pagination parameters being applied. This means **all** records will be loaded into
     * memory and the pagination will be applied in memory. This has huge performance implications. Even though the
     * default behavior is to allow this (a HHH90003004 warning will be logged in this case), we explicitly configured
     * the application to throw an exception in this case via the
     * `spring.jpa.properties.hibernate.query.fail_on_pagination_over_collection_fetch` property.
     */
    @Disabled
    @Test
    fun joinFetch() {
        // When
        val result = parentEntityRepository.joinFetch(PAGEABLE)

        // Then
        result.assert()
    }

    /**
     * Performs a query without a DISTINCT-clause. Now the [Page#content] will return 4 records instead of 5. Also,
     * the [Page#totalElements] will return 7 instead of 6. This is caused by [ParentEntity] `1` having 2 children
     * matching the filter, thus be duplicately returned in the cartesian product.
     */
    @Disabled
    @Test
    fun joinWithoutDistinct() {
        // When
        val result = parentEntityRepository.joinWithoutDistinct(PAGEABLE)

        // Then
        result.assert()
    }

    @Test
    fun joinWithDistinct() {
        // When
        val result = parentEntityRepository.joinWithDistinct(PAGEABLE)

        // Then
        result.assert()
    }

    @Test
    fun existsSubquery() {
        // When
        val result = parentEntityRepository.existsSubquery(PAGEABLE)

        // Then
        result.assert()
    }

    @Test
    fun `findAll - equivalent of joinWithDistinct`() {
        // When
        val result = parentEntityRepository.findAll(
            { root, query, builder ->
                query?.distinct(true)
                val child = root.join<Any, Any>("children")
                builder.greaterThanOrEqualTo(child.get("age"), 18)
            },
            PAGEABLE
        )

        // Then
        result.assert()
    }

    @Test
    fun `findAll - equivalent of existsSubquery`() {
        // When
        val result = parentEntityRepository.findAll(
            { root, query, builder ->
                builder.exists(query!!.subquery(ParentEntity::class.java).also { subquery ->
                    val subqueryRoot = subquery.from(root.model)
                    val child = subqueryRoot.join<Any, Any>("children")
                    subquery.where(
                        builder.equal(subqueryRoot, root),
                        builder.greaterThanOrEqualTo(child.get("age"), 18)
                    )
                })
            },
            PAGEABLE
        )

        // Then
        result.assert()
    }

    private fun Page<ParentEntity>.assert() {
        val selectCountBeforeComparison = QueryCountHolder.getGrandTotal().select

        assertThat(content).usingRecursiveComparison().isEqualTo(
            listOf(
                ParentEntity(
                    id = 1,
                    name = "John",
                    children = listOf(ChildEntity(id = 1, age = 18), ChildEntity(id = 2, age = 20))
                ),
                ParentEntity(id = 2, name = "Mary", children = listOf(ChildEntity(id = 3, age = 18))),
                ParentEntity(id = 3, name = "Peter", children = listOf(ChildEntity(id = 4, age = 19))),
                ParentEntity(id = 4, name = "Paula", children = listOf(ChildEntity(id = 5, age = 55))),
                ParentEntity(id = 5, name = "Jane", children = listOf(ChildEntity(id = 6, age = 18)))
            )
        )
        assertThat(totalPages).isEqualTo(2)
        assertThat(totalElements).isEqualTo(6)

        /* We will assert the select-count from before the recursive comparison. The recursive comparison will fetch
           all field values, which will trigger additional select queries for the lazy-loaded properties.

           The reason why we expect 2 select-queries is that besides the select query for the actual (paginated) data,
           we also require an additional select query to determine the total number of records/pages. */
        assertThat(selectCountBeforeComparison).isEqualTo(2)
    }

    class ProxyDataSourceBeanPostProcessor : BeanPostProcessor {

        override fun postProcessAfterInitialization(bean: Any, beanName: String): Any = when (bean) {
            is DataSource -> ProxyDataSourceBuilder.create(bean).countQuery().build()
            else -> bean
        }

    }

    private companion object {
        private val PAGEABLE = Pageable.ofSize(5)
    }

}