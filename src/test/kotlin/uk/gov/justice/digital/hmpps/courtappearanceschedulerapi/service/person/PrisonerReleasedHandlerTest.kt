package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PersonReference
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerMovementInformation
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReleased
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.DataGenerator.personIdentifier
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.DataGenerator.prisonCode
import java.time.LocalDate
import java.time.ZonedDateTime

@ExtendWith(MockitoExtension::class)
class PrisonerReleasedHandlerTest {
  @Mock
  lateinit var statusUpdater: PrisonerMovementStatusUpdater

  @InjectMocks
  lateinit var prisonerReleasedHandler: PrisonerReleasedHandler

  @Test
  fun `sent to court release starts scheduled appearances for the event date`() {
    val occurredAt = ZonedDateTime.parse("2026-12-24T10:15:30Z")
    val event = prisonerReleasedEvent(PrisonerMovementInformation.SENT_TO_COURT_REASON, occurredAt = occurredAt)
    prisonerReleasedHandler.handle(event)

    verify(statusUpdater).startScheduled(
      event.additionalInformation.nomsNumber,
      LocalDate.of(2026, 12, 24),
    )
  }

  @Test
  fun `sent to court release uses the London date of occurredAt`() {
    // 2026-06-24T23:30Z is 2026-06-25T00:30 in Europe/London (BST), so the date rolls over.
    val occurredAt = ZonedDateTime.parse("2026-06-24T23:30:00Z")
    val event = prisonerReleasedEvent(PrisonerMovementInformation.SENT_TO_COURT_REASON, occurredAt = occurredAt)
    prisonerReleasedHandler.handle(event)

    verify(statusUpdater).startScheduled(
      event.additionalInformation.nomsNumber,
      LocalDate.of(2026, 6, 25),
    )
  }

  @Test
  fun `released reason completes in progress appearances`() {
    val event = prisonerReleasedEvent("RELEASED")
    prisonerReleasedHandler.handle(event)

    verify(statusUpdater).completeInProgress(event.additionalInformation.nomsNumber)
  }

  @Test
  fun `released to hospital reason completes in progress appearances`() {
    val event = prisonerReleasedEvent("RELEASED_TO_HOSPITAL")
    prisonerReleasedHandler.handle(event)

    verify(statusUpdater).completeInProgress(event.additionalInformation.nomsNumber)
  }

  @Test
  fun `other release reasons do nothing`() {
    val event = prisonerReleasedEvent("ANY_OTHER_REASON")
    prisonerReleasedHandler.handle(event)

    verifyNoInteractions(statusUpdater)
  }

  private fun prisonerReleasedEvent(
    reason: String,
    personIdentifier: String = personIdentifier(),
    prisonCode: String = prisonCode(),
    occurredAt: ZonedDateTime = ZonedDateTime.parse("2026-12-24T10:15:30Z"),
  ) = PrisonerReleased(
    additionalInformation = PrisonerMovementInformation(personIdentifier, prisonCode, reason),
    personReference = PersonReference.withIdentifier(personIdentifier),
    occurredAt = occurredAt,
  )
}
