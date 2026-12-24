package uk.gov.justice.digital.hmpps.courtappearanceschedulerapi.events.domain

import java.time.ZonedDateTime

data class PrisonerUpdatedInformation(
  val nomsNumber: String,
  val categoriesChanged: Set<String>,
) : AdditionalInformation {
  companion object {
    val CATEGORIES_OF_INTEREST = setOf("PERSONAL_DETAILS", "LOCATION")
  }
}

data class PrisonerUpdated(
  override val additionalInformation: PrisonerUpdatedInformation,
  override val personReference: PersonReference,
) : DomainEvent<PrisonerUpdatedInformation> {
  override val eventType: String = EVENT_TYPE
  override val description: String = DESCRIPTION

  companion object {
    const val EVENT_TYPE: String = "prisoner-offender-search.prisoner.updated"
    const val DESCRIPTION: String = "Detail about the prisoner have changed"
  }
}

data class PrisonerMergedInformation(val removedNomsNumber: String, val nomsNumber: String) : AdditionalInformation

data class PrisonerMerged(
  override val additionalInformation: PrisonerMergedInformation,
  override val personReference: PersonReference,
) : DomainEvent<PrisonerMergedInformation> {
  override val eventType: String = EVENT_TYPE
  override val description: String = DESCRIPTION

  companion object {
    const val EVENT_TYPE: String = "prison-offender-events.prisoner.merged"
    const val DESCRIPTION: String = "Prisoner records merged"
  }
}

data class PrisonerMovementInformation(
  val nomsNumber: String,
  val prisonId: String,
  val reason: String,
) : AdditionalInformation {
  companion object {
    const val BOOKING_SWITCHED_REASON = "READMISSION_SWITCH_BOOKING"
    const val SENT_TO_COURT_REASON = "SENT_TO_COURT"
    val RELEASED_REASONS = setOf("RELEASED", "RELEASED_TO_HOSPITAL")
  }
}

data class PrisonerReceived(
  override val additionalInformation: PrisonerMovementInformation,
  override val personReference: PersonReference,
) : DomainEvent<PrisonerMovementInformation> {
  override val eventType: String = EVENT_TYPE
  override val description: String = DESCRIPTION

  companion object {
    const val EVENT_TYPE: String = "prisoner-offender-search.prisoner.received"
    const val DESCRIPTION: String = "A prisoner has been received into prison"
  }
}

data class PrisonerReleased(
  override val additionalInformation: PrisonerMovementInformation,
  override val personReference: PersonReference,
  override val occurredAt: ZonedDateTime,
) : DomainEvent<PrisonerMovementInformation> {
  override val eventType: String = EVENT_TYPE
  override val description: String = DESCRIPTION

  companion object {
    const val EVENT_TYPE: String = "prisoner-offender-search.prisoner.released"
    const val DESCRIPTION: String = "A prisoner has been released from prison"
  }
}
