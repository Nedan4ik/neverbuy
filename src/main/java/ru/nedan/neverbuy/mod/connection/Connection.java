package ru.nedan.neverbuy.mod.connection;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.*;
import ru.nedan.neverbuy.mod.connection.packet.Packet;

import java.net.URI;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class Connection {

    private final URI uri;
    private final Queue<Packet> packetQueue = new ConcurrentLinkedQueue<>();

    EventLoopGroup group = new MultiThreadIoEventLoopGroup(
            1,
            NioIoHandler.newFactory()
    );

    private final List<Consumer<Packet>> listeners =
            new CopyOnWriteArrayList<>();

    private WebSocketClientHandshaker handshaker;

    private Channel channel;

    public Connection(String uri) {
        this.uri = URI.create(uri);
    }

    public void connect() throws Exception {
        this.handshaker =
                WebSocketClientHandshakerFactory.newHandshaker(
                        uri,
                        WebSocketVersion.V13,
                        null,
                        false,
                        new DefaultHttpHeaders()
                );

        Bootstrap bootstrap = new Bootstrap();

        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ChannelPipeline pipeline = ch.pipeline();

                        pipeline.addLast(new HttpClientCodec());
                        pipeline.addLast(new HttpObjectAggregator(65536));

                        pipeline.addLast(new SimpleChannelInboundHandler<>() {

                            @Override
                            public void channelActive(ChannelHandlerContext ctx) {
                                handshaker.handshake(ctx.channel());
                            }

                            @Override
                            protected void channelRead0(
                                    ChannelHandlerContext ctx,
                                    Object msg
                            ) {
                                if (!handshaker.isHandshakeComplete()) {
                                    handshaker.finishHandshake(
                                            ctx.channel(),
                                            (FullHttpResponse) msg
                                    );

                                    Packet packet;
                                    while ((packet = packetQueue.poll()) != null) {
                                        sendPacket(packet);
                                    }

                                    return;
                                }

                                if (msg instanceof TextWebSocketFrame frame) {
                                    String text = frame.text();
                                    Packet packet = Packet.parse(text);

                                    listeners.forEach(listener -> {
                                        try {
                                            listener.accept(packet);
                                        } catch (Exception e) {
                                            e.printStackTrace(System.err);
                                        }
                                    });
                                }

                                if (msg instanceof CloseWebSocketFrame) {
                                    ctx.close();
                                }

                                if (msg instanceof PingWebSocketFrame) {
                                    ctx.writeAndFlush(
                                            new PongWebSocketFrame(
                                                    ((PingWebSocketFrame) msg).content().retain()
                                            )
                                    );
                                }
                            }
                        });
                    }
                });

        int port = uri.getPort() == -1
                ? (uri.getScheme().equals("wss") ? 443 : 80)
                : uri.getPort();

        ChannelFuture future = bootstrap.connect(
                uri.getHost(),
                port
        ).sync();

        channel = future.channel();
    }

    public void addListener(Consumer<Packet> listener) {
        listeners.add(listener);
    }

    public void sendPacket(Packet packet) {
        if (!isConnected()) {
            packetQueue.offer(packet);
            return;
        }

        channel.writeAndFlush(new TextWebSocketFrame(packet.toString()))
                .addListener(future -> {
                    if (!future.isSuccess()) {
                        packetQueue.offer(packet);
                        future.cause().printStackTrace(System.err);
                    }
                });
    }

    public void disconnect() {
        try {
            if (channel != null) {
                channel.close();
            }
        } finally {
            group.shutdownGracefully();
        }
    }

    public boolean isConnected() {
        return channel != null
                && channel.isActive()
                && handshaker.isHandshakeComplete();
    }

    private void _ping() {
        if (channel == null || !channel.isActive()) {
            return;
        }

        channel.writeAndFlush(new PingWebSocketFrame());
    }
}