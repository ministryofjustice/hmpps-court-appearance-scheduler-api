package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance

import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.data.jpa.domain.Specification
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

interface FindIdsRepository {
  fun findIds(spec: Specification<CourtAppearance>): List<UUID>
}

@Transactional(readOnly = true)
class FindIdsRepositoryImpl : FindIdsRepository {
  @PersistenceContext
  internal lateinit var entityManager: EntityManager

  override fun findIds(spec: Specification<CourtAppearance>): List<UUID> {
    val cb = entityManager.criteriaBuilder
    val query = cb.createQuery(UUID::class.java)
    val root = query.from(CourtAppearance::class.java)
    query.select(root.get(CourtAppearance::id.name))
      .where(spec.toPredicate(root, query, cb))

    return entityManager.createQuery(query).resultList
  }
}
