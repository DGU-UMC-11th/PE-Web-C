package com.umc.study.controller;

import com.umc.study.dto.BookResponse;
import com.umc.study.dto.CreateBookRequest;
import com.umc.study.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "도서 (3·4주차 실습)", description = "JPA 연습용 도서 API. 영화 서비스와는 무관해요.")
public class BookController {

    private final BookService bookService;

    @Operation(summary = "도서 목록 조회 (토큰 불필요)", description = "등록된 도서를 전부 돌려줍니다. 3·4주차 실습 API예요.")
    @GetMapping
    public List<BookResponse> getBooks() {
        return bookService.getBooks();
    }

    @Operation(
            summary = "도서 등록 (토큰 불필요)",
            description = """
                    도서를 하나 등록합니다. 3·4주차 실습 API예요.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 201 | - | 등록 성공 (공통 형식으로 감싸지 않아요) |
                    | 400 | COMMON4001 | 입력 규칙을 어겼을 때 |
                    | 404 | COMMON404 | 그런 카테고리가 없을 때 |
                    """
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse createBook(@Valid @RequestBody CreateBookRequest request) {
        return bookService.createBook(request);
    }
}
