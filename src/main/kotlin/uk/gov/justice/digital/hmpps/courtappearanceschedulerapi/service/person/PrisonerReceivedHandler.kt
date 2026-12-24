package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.service.person

import org.springframework.stereotype.Service
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.context.SchedulerContext
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.context.set
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.domain.DataSource
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerMovementInformation.Companion.BOOKING_SWITCHED_REASON
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain.PrisonerReceived
import uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.integration.nomis.MigrationClient

@Service
class PrisonerReceivedHandler(
  private val statusUpdater: PrisonerMovementStatusUpdater,
  private val migrationClient: MigrationClient,
) {
  fun handle(event: PrisonerReceived) {
    val info = event.additionalInformation
    SchedulerContext.get().copy(reason = event.description, source = DataSource.NOMIS).set()
    statusUpdater.completeInProgress(info.nomsNumber)
    if (info.reason == BOOKING_SWITCHED_REASON) migrationClient.requestRepair(info.nomsNumber)
  }
}
