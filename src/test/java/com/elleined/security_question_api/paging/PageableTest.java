package com.elleined.security_question_api.paging;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageableTest {

    @Test
    void pageRequestRejectsNonPositivePage() {
        assertThatThrownBy(() -> PageRequest.of(0, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page number must be greater than zero");
    }

    @Test
    void pageRequestRejectsNonPositiveSize() {
        assertThatThrownBy(() -> PageRequest.of(1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must be greater than zero");
    }

    @Test
    void pageRequestRejectsSizeExceedingMax() {
        assertThatThrownBy(() -> PageRequest.of(1, PageRequest.MAX_SIZE + 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must not exceed " + PageRequest.MAX_SIZE);
    }

    @Test
    void pageRequestComputesOffset() {
        assertThat(PageRequest.of(1, 5).offset()).isZero();
        assertThat(PageRequest.of(3, 5).offset()).isEqualTo(10);
    }

    @Test
    void pageableComputesPaginationMetadata() {
        Pageable<String> firstPage = Pageable.of(List.of("a", "b"), PageRequest.of(1, 2), 5);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
        assertThat(firstPage.hasNextPage()).isTrue();
        assertThat(firstPage.hasPreviousPage()).isFalse();
        assertThat(firstPage.getNextPage()).isEqualTo(2);
        assertThat(firstPage.getPreviousPage()).isNull();

        Pageable<String> middlePage = Pageable.of(List.of("c", "d"), PageRequest.of(2, 2), 5);
        assertThat(middlePage.hasNextPage()).isTrue();
        assertThat(middlePage.hasPreviousPage()).isTrue();
        assertThat(middlePage.getNextPage()).isEqualTo(3);
        assertThat(middlePage.getPreviousPage()).isEqualTo(1);

        Pageable<String> lastPage = Pageable.of(List.of("e"), PageRequest.of(3, 2), 5);
        assertThat(lastPage.hasNextPage()).isFalse();
        assertThat(lastPage.hasPreviousPage()).isTrue();
        assertThat(lastPage.getNextPage()).isNull();
        assertThat(lastPage.getPreviousPage()).isEqualTo(2);
    }

    @Test
    void emptyPageableHasNoPreviousOrNextPage() {
        Pageable<String> empty = Pageable.of(List.of(), PageRequest.of(1, 5), 0);
        assertThat(empty.getTotalPages()).isZero();
        assertThat(empty.hasNextPage()).isFalse();
        assertThat(empty.hasPreviousPage()).isFalse();
        assertThat(empty.getNextPage()).isNull();
        assertThat(empty.getPreviousPage()).isNull();
    }
}
