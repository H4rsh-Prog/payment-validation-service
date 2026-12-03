package com.h4rsh_prog.payment_validation_service.http;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.springframework.util.StreamUtils;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper{
    private byte[] body;

    public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException {
        super(request);
        this.body = StreamUtils.copyToByteArray(request.getInputStream());
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        return new CachedBodyServletRequestInputStream(this.body);
    }
}

class CachedBodyServletRequestInputStream extends ServletInputStream{
    private ByteArrayInputStream inputStream;

    public CachedBodyServletRequestInputStream(byte[] body) {
        this.inputStream = new ByteArrayInputStream(body);
    }

    @Override
    public boolean isFinished() {
        return  this.inputStream.available() == 0;
    }

    @Override
    public boolean isReady() {
        return true;
    }

    @Override
    public void setReadListener(ReadListener arg0) {
        throw ErrorEnum.PV_UNIMPLEMENTED_OPERATION.getError();
    }

    @Override
    public int read() throws IOException {
        return this.inputStream.read();
    }

}