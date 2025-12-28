package com.example.demo;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class Demo1ApplicationTests {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("findById() 호출 시 EAGER 전략으로 인해 리뷰까지 조회하는 쿼리가 한 번 더 실행된다.")
    void eagerLoadingTest() {
        // given
        Reservation reservation = new Reservation("test_reservation");
        reservationRepository.save(reservation);

        Review review = new Review("test_review", reservation);
        reviewRepository.save(review);

        em.flush();
        em.clear();

        // when
        System.out.println("\n--- findById() 호출 ---");
        Reservation foundReservation = reservationRepository.findById(reservation.getId()).get();
        System.out.println("--- findById() 종료 ---\n");

        // then
        assertThat(foundReservation).isNotNull();
        // 콘솔에 출력된 쿼리가 2개인지 확인 (Reservation 조회 + Review 조회)
    }

    @Test
    @DisplayName("엔티티로 조회 시 EAGER 관계인 Review를 추가로 조회한다.")
    void queryDslTest() {
        // given
        Reservation reservation = new Reservation("test_reservation");
        reservationRepository.save(reservation);

        Review review = new Review("test_review", reservation);
        reviewRepository.save(review);

        em.flush();
        em.clear();

        // when
        System.out.println("\n--- QueryDSL 엔티티 조회 호출 ---");
        Reservation foundReservation = reservationRepository.findById(reservation.getId()).get();
        System.out.println("--- QueryDSL 엔티티 조회 종료 ---\n");

        // then
        assertThat(foundReservation).isNotNull();
        // 콘솔에 출력된 쿼리가 2개인지 확인 (Reservation 조회 + Review 조회)
    }

    @Test
    @DisplayName("DTO 프로젝션을 사용하면 Reservation만 조회하는 쿼리만 1번 실행된다.")
    void queryDslDtoProjectionTest() {
        // given
        Reservation reservation = new Reservation("test_reservation");
        reservationRepository.save(reservation);

        Review review = new Review("test_review", reservation);
        reviewRepository.save(review);

        em.flush();
        em.clear();

        // when
        System.out.println("\n--- QueryDSL DTO 프로젝션 호출 ---");
        ReservationDto dto = reservationRepository.findReservationDtoById(reservation.getId()).get();
        System.out.println("--- QueryDSL DTO 프로젝션 종료 ---\n");

        // then
        assertThat(dto).isNotNull();
        assertThat(dto.getName()).isEqualTo("test_reservation");
        // 콘솔에 출력된 쿼리가 1개인지 확인
    }
}
