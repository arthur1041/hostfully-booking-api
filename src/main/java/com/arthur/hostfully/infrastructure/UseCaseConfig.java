package com.arthur.hostfully.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.arthur.hostfully.application.usecases.block.CreateBlockUseCase;
import com.arthur.hostfully.application.usecases.block.DeleteBlockUseCase;
import com.arthur.hostfully.application.usecases.block.UpdateBlockUseCase;
import com.arthur.hostfully.application.usecases.booking.CancelBookingUseCase;
import com.arthur.hostfully.application.usecases.booking.CreateBookingUseCase;
import com.arthur.hostfully.application.usecases.booking.DeleteBookingUseCase;
import com.arthur.hostfully.application.usecases.booking.GetBookingUseCase;
import com.arthur.hostfully.application.usecases.booking.ListBookingsUseCase;
import com.arthur.hostfully.application.usecases.booking.RebookBookingUseCase;
import com.arthur.hostfully.application.usecases.booking.UpdateBookingUseCase;
import com.arthur.hostfully.domain.block.BlockBookingOverlapSpecification;
import com.arthur.hostfully.domain.block.BlockFactory;
import com.arthur.hostfully.domain.block.BlockGateway;
import com.arthur.hostfully.domain.block.BlockOverlapSpecification;
import com.arthur.hostfully.domain.booking.BookingBlockOverlapSpecification;
import com.arthur.hostfully.domain.booking.BookingFactory;
import com.arthur.hostfully.domain.booking.BookingGateway;
import com.arthur.hostfully.domain.booking.BookingOverlapSpecification;
import com.arthur.hostfully.domain.guest.GuestGateway;
import com.arthur.hostfully.domain.property.PropertyGateway;

@Configuration
public class UseCaseConfig {

  @Bean
  public BookingOverlapSpecification bookingOverlapSpecification(BookingGateway bookingGateway) {
    return new BookingOverlapSpecification(bookingGateway);
  }

  @Bean
  public BookingBlockOverlapSpecification bookingBlockOverlapSpecification(BlockGateway blockGateway) {
    return new BookingBlockOverlapSpecification(blockGateway);
  }

  @Bean
  public BlockOverlapSpecification blockOverlapSpecification(BlockGateway blockGateway) {
    return new BlockOverlapSpecification(blockGateway);
  }

  @Bean
  public BlockBookingOverlapSpecification blockBookingOverlapSpecification(BookingGateway bookingGateway) {
    return new BlockBookingOverlapSpecification(bookingGateway);
  }

  @Bean
  public BookingFactory bookingFactory(
      BookingOverlapSpecification bookingOverlapSpecification,
      BookingBlockOverlapSpecification bookingBlockOverlapSpecification) {

    return new BookingFactory(
        bookingOverlapSpecification,
        bookingBlockOverlapSpecification);
  }

  @Bean
  public BlockFactory blockFactory(
      BlockOverlapSpecification blockOverlapSpecification,
      BlockBookingOverlapSpecification blockBookingOverlapSpecification) {

    return new BlockFactory(blockOverlapSpecification, blockBookingOverlapSpecification);
  }

  @Bean
  public CreateBookingUseCase createBookingUseCase(
      BookingFactory bookingFactory,
      BookingGateway bookingGateway,
      PropertyGateway propertyGateway,
      GuestGateway guestGateway) {

    return new CreateBookingUseCase(
        bookingFactory,
        bookingGateway,
        propertyGateway,
        guestGateway);
  }

  @Bean
  public CancelBookingUseCase cancelBookingUseCase(
      BookingGateway bookingGateway) {

    return new CancelBookingUseCase(bookingGateway);
  }

  @Bean
  public ListBookingsUseCase listBookingsUseCase(
      BookingGateway bookingGateway) {

    return new ListBookingsUseCase(bookingGateway);
  }

  @Bean
  public GetBookingUseCase getBookingUseCase(BookingGateway bookingGateway) {
    return new GetBookingUseCase(bookingGateway);
  }

  @Bean
  public UpdateBookingUseCase updateBookingUseCase(
      BookingGateway bookingGateway,
      GuestGateway guestGateway,
      BlockGateway blockGateway) {

    return new UpdateBookingUseCase(
        bookingGateway,
        guestGateway,
        blockGateway);
  }

  @Bean
  public RebookBookingUseCase rebookBookingUseCase(
      BookingGateway bookingGateway,
      BlockGateway blockGateway) {

    return new RebookBookingUseCase(
        bookingGateway,
        blockGateway);
  }

  @Bean
  public DeleteBookingUseCase deleteBookingUseCase(BookingGateway bookingGateway) {
    return new DeleteBookingUseCase(bookingGateway);
  }

  @Bean
  public CreateBlockUseCase createBlockUseCase(BlockGateway blockGateway, PropertyGateway propertyGateway,
      BlockFactory blockFactory) {
    return new CreateBlockUseCase(blockGateway, propertyGateway, blockFactory);
  }

  @Bean
  public UpdateBlockUseCase updateBlockUseCase(BlockGateway blockGateway, BookingGateway bookingGateway) {
    return new UpdateBlockUseCase(blockGateway, bookingGateway);
  }

  @Bean
  public DeleteBlockUseCase deleteBlockUseCase(BlockGateway blockGateway, BookingGateway bookingGateway) {
    return new DeleteBlockUseCase(blockGateway);
  }

}