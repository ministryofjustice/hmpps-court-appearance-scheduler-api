package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person

import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceRepository
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceStatus
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceStatusRepository
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.appearanceMatchesPersonIdentifier
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.appearanceStatusCodeIn
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.getStatusByCode
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.startsOnOrAfter
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.startsOnOrBefore
import java.time.LocalDate

@Service
class PrisonerMovementStatusUpdater(
  private val transactionTemplate: TransactionTemplate,
  private val appearanceRepository: CourtAppearanceRepository,
  private val statusRepository: CourtAppearanceStatusRepository,
) {
  fun completeInProgress(personIdentifier: String) {
    transactionTemplate.executeWithoutResult {
      appearanceRepository.findAll(
        appearanceMatchesPersonIdentifier(personIdentifier, null)
          .and(appearanceStatusCodeIn(setOf(CourtAppearanceStatus.Code.IN_PROGRESS))),
      ).forEach { it.calculateStatus(statusRepository::getStatusByCode, completeOverride = true) }
    }
  }

  fun startScheduled(personIdentifier: String, date: LocalDate) {
    transactionTemplate.executeWithoutResult {
      appearanceRepository.findAll(
        appearanceMatchesPersonIdentifier(personIdentifier, null)
          .and(appearanceStatusCodeIn(setOf(CourtAppearanceStatus.Code.SCHEDULED)))
          .and(startsOnOrAfter(date))
          .and(startsOnOrBefore(date)),
      ).forEach { it.calculateStatus(statusRepository::getStatusByCode, inProgressOverride = true) }
    }
  }
}
