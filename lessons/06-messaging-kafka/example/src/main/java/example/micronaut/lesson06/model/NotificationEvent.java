package example.micronaut.lesson06.model;

import io.micronaut.core.annotation.Introspected;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event representing a notification to be sent.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class NotificationEvent {

  /** Notification ID. */
  private String notificationId;

  /** User ID to notify. */
  private String userId;

  /** Notification type (EMAIL, SMS, PUSH). */
  private String type;

  /** Notification message. */
  private String message;

  /** Timestamp when notification was created. */
  private Instant createdAt;
}
