package com.a2z.ttms.controller;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okio.BufferedSink;
import okio.Okio;
import okio.Sink;
import okio.Timeout;

public class ProgressRequestBody extends RequestBody {
    private static final int DEFAULT_BUFFER_SIZE = 2048;

    private final RequestBody requestBody;
    private final ProgressListener listener;

    public ProgressRequestBody(RequestBody requestBody, ProgressListener listener) {
        this.requestBody = requestBody;
        this.listener = listener;
    }

    @Override
    public MediaType contentType() {
        return requestBody.contentType();
    }

    @Override
    public long contentLength() throws IOException {
        return requestBody.contentLength();
    }

    @Override
    public void writeTo(BufferedSink sink) throws IOException {
        BufferedSink bufferedSink = Okio.buffer(createProgressSink(sink));
        requestBody.writeTo(bufferedSink);
        bufferedSink.flush();
    }

    private Sink createProgressSink(Sink sink) {
        return new Sink() {
            long bytesWritten = 0L;

            @Override
            public void write(okio.Buffer source, long byteCount) throws IOException {
                bytesWritten += byteCount;
                listener.onProgress(bytesWritten, contentLength(), bytesWritten == contentLength());
                sink.write(source, byteCount);
            }

            @Override
            public void flush() throws IOException {
                sink.flush();
            }

            @Override
            public Timeout timeout() {
                return sink.timeout();
            }

            @Override
            public void close() throws IOException {
                sink.close();
            }
        };
    }

    public interface ProgressListener {
        void onProgress(long bytesRead, long contentLength, boolean done);
    }
}

