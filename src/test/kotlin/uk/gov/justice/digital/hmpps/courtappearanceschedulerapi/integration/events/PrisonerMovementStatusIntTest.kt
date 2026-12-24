package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.events

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceMovement
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceStatus
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.CourtAppearanceStatusRepository
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.appearance.getStatusByCode
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PersonReference
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerMovementInformation
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReceived
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReleased
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.DataGenerator.prisonCode
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.IntegrationTest
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.config.CourtAppearanceOperations
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.config.CourtAppearanceOperations.Companion.courtAppearance
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person.PrisonerReceivedHandler
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person.PrisonerReleasedHandler
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class PrisonerMovementStatusIntTest(
  @Autowired cao: CourtAppearanceOperations,
  @Autowired private val receivedHandler: PrisonerReceivedHandler,
  @Autowired private val releasedHandler: PrisonerReleasedHandler,
  @Autowired private val statusRepository: CourtAppearanceStatusRepository,
) : IntegrationTest(),
  CourtAppearanceOperations by cao {

  private val date = LocalDate.now().plusDays(7)

  @Test
  fun `sent to court starts an appearance and received completes it`() {
    val appearance = givenCourtAppearance(courtAppearance(start = date.atTime(10, 0)))
    val person = appearance.person.identifier

    sendDomainEvent(released(person, "SENT_TO_COURT"))
    waitUntil { statusOf(appearance.id) == CourtAppearanceStatus.Code.IN_PROGRESS }

    // a later recalculation must not revert the status
    transactionTemplate.executeWithoutResult {
      findCourtAppearance(appearance.id)!!.calculateStatus(statusRepository::getStatusByCode)
    }
    assertThat(statusOf(appearance.id)).isEqualTo(CourtAppearanceStatus.Code.IN_PROGRESS)

    sendDomainEvent(received(person))
    waitUntil { statusOf(appearance.id) == CourtAppearanceStatus.Code.COMPLETED }
  }

  @Test
  fun `release reasons complete an in progress appearance`() {
    listOf("RELEASED", "RELEASED_TO_HOSPITAL").forEach { reason ->
      val appearance = givenCourtAppearance(
        courtAppearance(start = date.atTime(10, 0), movements = listOf(movement(CourtAppearanceMovement.Direction.OUT))),
      )

      releasedHandler.handle(released(appearance.person.identifier, reason))

      assertThat(statusOf(appearance.id)).isEqualTo(CourtAppearanceStatus.Code.COMPLETED)
    }
  }

  @Test
  fun `sent to court ignores appearances on other dates`() {
    val appearance = givenCourtAppearance(courtAppearance(start = date.plusDays(1).atTime(10, 0)))

    releasedHandler.handle(released(appearance.person.identifier, "SENT_TO_COURT"))

    assertThat(statusOf(appearance.id)).isEqualTo(CourtAppearanceStatus.Code.SCHEDULED)
  }

  @Test
  fun `received does not affect a scheduled appearance`() {
    val appearance = givenCourtAppearance(courtAppearance(start = date.atTime(10, 0)))

    receivedHandler.handle(received(appearance.person.identifier))

    assertThat(statusOf(appearance.id)).isEqualTo(CourtAppearanceStatus.Code.SCHEDULED)
  }

  private fun statusOf(id: UUID) = findCourtAppearance(id)!!.status.code

  private fun released(person: String, reason: String) = PrisonerReleased(
    PrisonerMovementInformation(person, prisonCode(), reason),
    PersonReference.withIdentifier(person),
    date.atTime(9, 0).atZone(ZoneId.of("Europe/London")),
  )

  private fun received(person: String) = PrisonerReceived(
    PrisonerMovementInformation(person, prisonCode(), "RETURN_FROM_COURT"),
    PersonReference.withIdentifier(person),
  )
}
