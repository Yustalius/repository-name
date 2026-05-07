package ru.bulgakov.booking.extension;

import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.platform.commons.support.AnnotationSupport;
import ru.bulgakov.booking.dto.BookingDTO;
import ru.bulgakov.booking.steps.BookingSteps;

public class RandomBookingExtension implements BeforeEachCallback, ParameterResolver {
  public static final Namespace NAMESPACE = Namespace.create(RandomBookingExtension.class);

  private final BookingSteps bookingSteps = new BookingSteps();

  @Override
  public void beforeEach(ExtensionContext context) throws Exception {
    AnnotationSupport.findAnnotation(context.getRequiredTestMethod(), RandomBooking.class)
        .ifPresent(anno -> {
          BookingDTO booking = bookingSteps.createBooking(BookingSteps.randomBooking());

          context.getStore(NAMESPACE).put(
              context.getUniqueId(),
              booking
          );
        });
  }

  @Override
  public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
    return parameterContext.getParameter().getType().isAssignableFrom(BookingDTO.class);
  }

  @Override
  public BookingDTO resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) throws ParameterResolutionException {
    return extensionContext.getStore(NAMESPACE).get(
        extensionContext.getUniqueId(),
        BookingDTO.class
    );
  }
}
