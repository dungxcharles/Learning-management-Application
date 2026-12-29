package com.learnclass.config;

import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;

/**
 * KT-008: từ chối ký tự NUL trong tham số chuỗi (query, multipart), cùng quy tắc với JSON ở {@link JacksonConfig}.
 * Lỗi thành MethodArgumentTypeMismatchException → 400 kèm tên trường.
 */
@ControllerAdvice
public class TextParameterAdvice {

    @InitBinder
    void rejectNulCharacters(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text != null && text.indexOf('\0') >= 0) {
                    throw new IllegalArgumentException("NUL character is not allowed");
                }
                setValue(text);
            }
        });
    }
}
