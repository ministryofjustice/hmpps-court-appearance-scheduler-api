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
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReceived
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.DataGenerator.personIdentifier
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.DataGenerator.prisonCode
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.nomis.MigrationClient

@ExtendWith(MockitoExtension::class)
class PrisonerReceivedHandlerTest {
  @Mock
  lateinit var statusUpdater: PrisonerMovementStatusUpdater

  @Mock
  lateinit var migrationClient: MigrationClient

  @InjectMocks
  lateinit var prisonerReceivedHandler: PrisonerReceivedHandler

  @Test
  fun `booking switch event calls migration repair (resync)`() {
    val event = prisonerReceivedEvent(PrisonerMovementInformation.BOOKING_SWITCHED_REASON)
    prisonerReceivedHandler.handle(event)

    verify(migrationClient).requestRepair(event.additionalInformation.nomsNumber)
  }

  @Test
  fun `other received reasons complete appearances without a repair`() {
    val event = prisonerReceivedEvent("ANY_OTHER_REASON")
    prisonerReceivedHandler.handle(event)

    verify(statusUpdater).completeInProgress(event.additionalInformation.nomsNumber)
    verifyNoInteractions(migrationClient)
  }

  private fun prisonerReceivedEvent(
    reason: String,
    personIdentifier: String = personIdentifier(),
    prisonCode: String = prisonCode(),
  ) = PrisonerReceived(PrisonerMovementInformation(personIdentifier, prisonCode, reason), PersonReference.withIdentifier(personIdentifier))
}
