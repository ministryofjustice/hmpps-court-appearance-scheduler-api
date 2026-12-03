package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearance
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceMovement
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceMovementRepository
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceReason
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceRepository
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.getAppearance
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.getMovement
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.model.integration.IntegrationAppearance
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.model.integration.IntegrationMovement
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.model.integration.IntegrationReason
import java.util.UUID

@Service
class IntegrationRetriever(
  private val appearanceRepository: CourtAppearanceRepository,
  private val movementRepository: CourtAppearanceMovementRepository,
) {
  fun appearance(id: UUID): IntegrationAppearance = appearanceRepository.getAppearance(id).forIntegration()

  fun movementsForAppearance(id: UUID): List<IntegrationMovement> = movementRepository.findAllForAppearance(id).map { it.forIntegration() }

  fun movement(id: UUID): IntegrationMovement = movementRepository.getMovement(id).forIntegration()
}

private fun CourtAppearance.forIntegration() = IntegrationAppearance(
  id,
  person.identifier,
  person.prisonCode ?: "OUT",
  courtCode.code,
  reason.forIntegration(),
  start,
  end,
  comments,
)

private fun CourtAppearanceMovement.forIntegration() = IntegrationMovement(
  id,
  courtAppearance?.id,
  person.identifier,
  prisonCode,
  courtCode,
  direction,
  reason.forIntegration(),
  occurredAt,
  comments,
)

private fun CourtAppearanceReason.forIntegration() = IntegrationReason(code, description)
