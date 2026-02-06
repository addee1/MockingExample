package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class BookingSystemTest {

    @Mock
    TimeProvider timeProvider;

    @Mock
    RoomRepository roomRepository;

    @Mock
    NotificationService notificationService;

    @InjectMocks
    BookingSystem bookingSystem;

    @ParameterizedTest(
            name = "should throw IllegalArgumentException when input is invalid: roomId={0}, start={1}, end={2}"
    )
    @MethodSource("invalidBookingInputs")
    void shouldThrowExceptionWhenInputIsInvalid(String roomId, LocalDateTime start, LocalDateTime end) {
        assertThatThrownBy(() ->
                bookingSystem.bookRoom(roomId, start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReturnTrueAndSaveRoomWhenBookingIsSuccessful() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        Room room = new Room("R1", "Test room");

        when(timeProvider.getCurrentTime()).thenReturn(now);
        when(roomRepository.findById("R1")).thenReturn(Optional.of(room));

        boolean result = bookingSystem.bookRoom("R1", start, end);

        assertThat(result).isTrue();
        verify(roomRepository).save(room);
    }

    @Test
    void shouldThrowExceptionWhenRoomDoesNotExist() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        when(timeProvider.getCurrentTime()).thenReturn(now);
        when(roomRepository.findById("R1")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                bookingSystem.bookRoom("R1", start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenBookingIsInThePast() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime past = now.minusHours(1);
        LocalDateTime end = now.plusHours(1);

        when(timeProvider.getCurrentTime()).thenReturn(now);

        assertThatThrownBy(() ->
                bookingSystem.bookRoom("R1", past, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenEndIsBeforeStart() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.plusHours(2);
        LocalDateTime end = now.plusHours(1);

        when(timeProvider.getCurrentTime()).thenReturn(now);

        assertThatThrownBy(() ->
                bookingSystem.bookRoom("R1", start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReturnFalseWhenRoomIsNotAvailable() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.plusHours(1);
        LocalDateTime end = now.plusHours(2);

        Room room = new Room("R1", "Test room");

        when(timeProvider.getCurrentTime()).thenReturn(now);
        when(roomRepository.findById("R1")).thenReturn(Optional.of(room));

        bookingSystem.bookRoom("R1", start, end);

        boolean result = bookingSystem.bookRoom("R1", start, end);

        assertThat(result).isFalse();
    }

    @ParameterizedTest
    @MethodSource("invalidAvailableRoomInputs")
    void shouldThrowExceptionWhenGetAvailableRoomsInputIsInvalid(LocalDateTime start, LocalDateTime end) {
        assertThatThrownBy(() ->
                bookingSystem.getAvailableRooms(start, end)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowExceptionWhenCancelBookingIdIsNull() {
        assertThatThrownBy(() ->
                bookingSystem.cancelBooking(null)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldReturnOnlyAvailableRooms() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = start.plusHours(2);

        Room availableRoom = mock(Room.class);
        Room unavailableRoom = mock(Room.class);

        when(availableRoom.isAvailable(start, end)).thenReturn(true);
        when(unavailableRoom.isAvailable(start, end)).thenReturn(false);
        when(roomRepository.findAll()).thenReturn(
                java.util.List.of(availableRoom, unavailableRoom)
        );

        var result = bookingSystem.getAvailableRooms(start, end);

        assertThat(result)
                .hasSize(1)
                .containsExactly(availableRoom);
    }

    @Test
    void shouldCancelExistingBookingSuccessfully() throws NotificationException {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(1);

        when(timeProvider.getCurrentTime()).thenReturn(now);

        Booking booking = mock(Booking.class);
        when(booking.getStartTime()).thenReturn(future);

        Room room = mock(Room.class);
        when(room.hasBooking("B1")).thenReturn(true);
        when(room.getBooking("B1")).thenReturn(booking);

        when(roomRepository.findAll()).thenReturn(java.util.List.of(room));

        boolean result = bookingSystem.cancelBooking("B1");

        assertThat(result).isTrue();
        verify(room).removeBooking("B1");
        verify(roomRepository).save(room);
    }

    @Test
    void shouldReturnFalseWhenBookingDoesNotExist() throws NotificationException {
        when(roomRepository.findAll()).thenReturn(java.util.List.of());

        boolean result = bookingSystem.cancelBooking("NOT_FOUND");

        assertThat(result).isFalse();
        verify(roomRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenBookingAlreadyStarted() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime pastStart = now.minusDays(1);

        when(timeProvider.getCurrentTime()).thenReturn(now);

        Booking booking = mock(Booking.class);
        when(booking.getStartTime()).thenReturn(pastStart);

        Room room = mock(Room.class);
        when(room.hasBooking("B1")).thenReturn(true);
        when(room.getBooking("B1")).thenReturn(booking);

        when(roomRepository.findAll()).thenReturn(java.util.List.of(room));

        assertThatThrownBy(() ->
                bookingSystem.cancelBooking("B1")
        ).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Kan inte avboka");
    }



    static Stream<Object[]> invalidBookingInputs() {
        LocalDateTime future = LocalDateTime.now().plusHours(1);

        return Stream.of(
                new Object[]{null, future, future.plusHours(1)},
                new Object[]{"R1", null, future.plusHours(1)},
                new Object[]{"R1", future, null}
        );
    }

    static Stream<Object[]> invalidAvailableRoomInputs() {
        LocalDateTime future = LocalDateTime.now().plusHours(1);
        return Stream.of(
                new Object[]{null, future},
                new Object[]{future, null},
                new Object[]{null, null}
        );
    }
}
