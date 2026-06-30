package com.example.testSite;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ReservationService {

    private final Map<Long, Reservation> reservationMap;
    private final AtomicLong idCounter;

    public ReservationService() {
        reservationMap = new HashMap<>();
        idCounter = new AtomicLong();
    }

    public Reservation getReservationById(Long id) {
        if (!reservationMap.containsKey(id)){
            throw new NoSuchElementException();
        }
        return reservationMap.get(id);
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> list = List.copyOf(reservationMap.values());
        return list;
    }

    public Reservation createReservation(Reservation reservationToCreate) {
        if (reservationToCreate.id() != null) {
            throw new IllegalArgumentException("Id should be empty!");
        }
        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("Status should be empty!");
        }
        var newReservation = new Reservation(
                idCounter.incrementAndGet(),
                reservationToCreate.userId(),
                reservationToCreate.roomId(),
                reservationToCreate.startDate(),
                reservationToCreate.endDate(),
                ReservationStatus.PENDING
        );
        reservationMap.put(newReservation.id(), newReservation);
        return newReservation;
    }

    public Reservation updateReservation(Long id, Reservation reservationToUpdate) {
        if (!reservationMap.containsKey(id)) {
            throw new NoSuchElementException("Not found reservation by id = " + id);
        }
        Reservation reservation = reservationMap.get(id);
        if (reservation.status() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Can not modify no Pending reservation");
        }
        Reservation reservationUpdated = new Reservation(
                reservation.id(),
                reservationToUpdate.userId(),
                reservationToUpdate.roomId(),
                reservationToUpdate.startDate(),
                reservationToUpdate.endDate(),
                ReservationStatus.PENDING
        );
        reservationMap.put(reservation.id(), reservationUpdated);
        return reservationUpdated;
    }

    public void deleteReservation(Long id) {
        if (!reservationMap.containsKey(id)) {
            throw new NoSuchElementException("Not found reservation by id = " + id);
        }
        reservationMap.remove(id);
    }

    public Reservation approveReservation(Long id) {
        if (!reservationMap.containsKey(id)) {
            throw new NoSuchElementException("Not found reservation by id = " + id);
        }
        Reservation reservation = reservationMap.get(id);
        if (reservation.status() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Can not modify no Pending reservation");
        }
        if (isReservationConflict(reservation)) {
            throw new IllegalStateException("Can not modify conflict reservation");
        }
        Reservation newReservation = new Reservation(
                reservation.id(),
                reservation.userId(),
                reservation.roomId(),
                reservation.startDate(),
                reservation.endDate(),
                ReservationStatus.APPROVED
        );
        reservationMap.put(reservation.id(), newReservation);
        return newReservation;
    }

    private boolean isReservationConflict(
            Reservation reservation
    ) {
        for (Reservation existingReservations: reservationMap.values()){
            if (reservation.id().equals(existingReservations.id()))
                continue;
            if (!reservation.roomId().equals(existingReservations.roomId()))
                continue;
            if (reservation.startDate().isBefore(existingReservations.endDate())
                && existingReservations.startDate().isBefore(reservation.endDate())
            ){
                return true;
            }
        }
        return false;
    }
}
