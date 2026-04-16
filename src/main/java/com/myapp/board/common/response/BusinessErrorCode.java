package com.myapp.board.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusinessErrorCode {

    // 성공
    SUCCESS(200, "S000", "성공"),
    CREATED(201, "S001", "생성 완료"),

    // 게시글 (P)
    POST_NOT_FOUND(404, "P001", "게시글을 찾을 수 없습니다."),
    POST_ALREADY_DELETED(400, "P002", "이미 삭제된 게시글입니다."),

    // 댓글 (C)
    COMMENT_NOT_FOUND(404, "C001", "댓글을 찾을 수 없습니다."),
    COMMENT_ALREADY_DELETED(400, "C002", "이미 삭제된 댓글입니다."),
    COMMENT_POST_MISMATCH(400, "C003", "해당 게시글의 댓글이 아닙니다."),

    // 공통 (G)
    INVALID_INPUT(400, "G001", "잘못된 입력값입니다."),
    METHOD_NOT_ALLOWED(405, "G002", "허용되지 않는 HTTP 메서드입니다."),
    INTERNAL_SERVER_ERROR(500, "G999", "서버 내부 오류가 발생했습니다.");

    private final int httpStatus;
    private final String code;
    private final String message;
}
