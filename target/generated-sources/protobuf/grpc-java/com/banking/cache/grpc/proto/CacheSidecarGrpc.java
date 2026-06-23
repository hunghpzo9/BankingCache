package com.banking.cache.grpc.proto;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * ─────────────────────────────────────────────────────────────────────────────
 *  Cache Sidecar Service
 *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
 * ─────────────────────────────────────────────────────────────────────────────
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class CacheSidecarGrpc {

  private CacheSidecarGrpc() {}

  public static final java.lang.String SERVICE_NAME = "banking.cache.v1.CacheSidecar";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.GetBalanceRequest,
      com.banking.cache.grpc.proto.GetBalanceResponse> getGetBalanceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetBalance",
      requestType = com.banking.cache.grpc.proto.GetBalanceRequest.class,
      responseType = com.banking.cache.grpc.proto.GetBalanceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.GetBalanceRequest,
      com.banking.cache.grpc.proto.GetBalanceResponse> getGetBalanceMethod() {
    io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.GetBalanceRequest, com.banking.cache.grpc.proto.GetBalanceResponse> getGetBalanceMethod;
    if ((getGetBalanceMethod = CacheSidecarGrpc.getGetBalanceMethod) == null) {
      synchronized (CacheSidecarGrpc.class) {
        if ((getGetBalanceMethod = CacheSidecarGrpc.getGetBalanceMethod) == null) {
          CacheSidecarGrpc.getGetBalanceMethod = getGetBalanceMethod =
              io.grpc.MethodDescriptor.<com.banking.cache.grpc.proto.GetBalanceRequest, com.banking.cache.grpc.proto.GetBalanceResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetBalance"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.GetBalanceRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.GetBalanceResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CacheSidecarMethodDescriptorSupplier("GetBalance"))
              .build();
        }
      }
    }
    return getGetBalanceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.ComputeBalanceRequest,
      com.banking.cache.grpc.proto.ComputeBalanceResponse> getComputeBalanceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ComputeBalance",
      requestType = com.banking.cache.grpc.proto.ComputeBalanceRequest.class,
      responseType = com.banking.cache.grpc.proto.ComputeBalanceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.ComputeBalanceRequest,
      com.banking.cache.grpc.proto.ComputeBalanceResponse> getComputeBalanceMethod() {
    io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.ComputeBalanceRequest, com.banking.cache.grpc.proto.ComputeBalanceResponse> getComputeBalanceMethod;
    if ((getComputeBalanceMethod = CacheSidecarGrpc.getComputeBalanceMethod) == null) {
      synchronized (CacheSidecarGrpc.class) {
        if ((getComputeBalanceMethod = CacheSidecarGrpc.getComputeBalanceMethod) == null) {
          CacheSidecarGrpc.getComputeBalanceMethod = getComputeBalanceMethod =
              io.grpc.MethodDescriptor.<com.banking.cache.grpc.proto.ComputeBalanceRequest, com.banking.cache.grpc.proto.ComputeBalanceResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ComputeBalance"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.ComputeBalanceRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.ComputeBalanceResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CacheSidecarMethodDescriptorSupplier("ComputeBalance"))
              .build();
        }
      }
    }
    return getComputeBalanceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.UpdateBalanceRequest,
      com.banking.cache.grpc.proto.UpdateBalanceResponse> getUpdateBalanceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateBalance",
      requestType = com.banking.cache.grpc.proto.UpdateBalanceRequest.class,
      responseType = com.banking.cache.grpc.proto.UpdateBalanceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.UpdateBalanceRequest,
      com.banking.cache.grpc.proto.UpdateBalanceResponse> getUpdateBalanceMethod() {
    io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.UpdateBalanceRequest, com.banking.cache.grpc.proto.UpdateBalanceResponse> getUpdateBalanceMethod;
    if ((getUpdateBalanceMethod = CacheSidecarGrpc.getUpdateBalanceMethod) == null) {
      synchronized (CacheSidecarGrpc.class) {
        if ((getUpdateBalanceMethod = CacheSidecarGrpc.getUpdateBalanceMethod) == null) {
          CacheSidecarGrpc.getUpdateBalanceMethod = getUpdateBalanceMethod =
              io.grpc.MethodDescriptor.<com.banking.cache.grpc.proto.UpdateBalanceRequest, com.banking.cache.grpc.proto.UpdateBalanceResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateBalance"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.UpdateBalanceRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.UpdateBalanceResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CacheSidecarMethodDescriptorSupplier("UpdateBalance"))
              .build();
        }
      }
    }
    return getUpdateBalanceMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.InvalidateRequest,
      com.banking.cache.grpc.proto.InvalidateResponse> getInvalidateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Invalidate",
      requestType = com.banking.cache.grpc.proto.InvalidateRequest.class,
      responseType = com.banking.cache.grpc.proto.InvalidateResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.InvalidateRequest,
      com.banking.cache.grpc.proto.InvalidateResponse> getInvalidateMethod() {
    io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.InvalidateRequest, com.banking.cache.grpc.proto.InvalidateResponse> getInvalidateMethod;
    if ((getInvalidateMethod = CacheSidecarGrpc.getInvalidateMethod) == null) {
      synchronized (CacheSidecarGrpc.class) {
        if ((getInvalidateMethod = CacheSidecarGrpc.getInvalidateMethod) == null) {
          CacheSidecarGrpc.getInvalidateMethod = getInvalidateMethod =
              io.grpc.MethodDescriptor.<com.banking.cache.grpc.proto.InvalidateRequest, com.banking.cache.grpc.proto.InvalidateResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Invalidate"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.InvalidateRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.InvalidateResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CacheSidecarMethodDescriptorSupplier("Invalidate"))
              .build();
        }
      }
    }
    return getInvalidateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.BatchGetBalanceRequest,
      com.banking.cache.grpc.proto.BatchGetBalanceResponse> getBatchGetBalanceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "BatchGetBalance",
      requestType = com.banking.cache.grpc.proto.BatchGetBalanceRequest.class,
      responseType = com.banking.cache.grpc.proto.BatchGetBalanceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.BatchGetBalanceRequest,
      com.banking.cache.grpc.proto.BatchGetBalanceResponse> getBatchGetBalanceMethod() {
    io.grpc.MethodDescriptor<com.banking.cache.grpc.proto.BatchGetBalanceRequest, com.banking.cache.grpc.proto.BatchGetBalanceResponse> getBatchGetBalanceMethod;
    if ((getBatchGetBalanceMethod = CacheSidecarGrpc.getBatchGetBalanceMethod) == null) {
      synchronized (CacheSidecarGrpc.class) {
        if ((getBatchGetBalanceMethod = CacheSidecarGrpc.getBatchGetBalanceMethod) == null) {
          CacheSidecarGrpc.getBatchGetBalanceMethod = getBatchGetBalanceMethod =
              io.grpc.MethodDescriptor.<com.banking.cache.grpc.proto.BatchGetBalanceRequest, com.banking.cache.grpc.proto.BatchGetBalanceResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "BatchGetBalance"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.BatchGetBalanceRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.banking.cache.grpc.proto.BatchGetBalanceResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CacheSidecarMethodDescriptorSupplier("BatchGetBalance"))
              .build();
        }
      }
    }
    return getBatchGetBalanceMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static CacheSidecarStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CacheSidecarStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CacheSidecarStub>() {
        @java.lang.Override
        public CacheSidecarStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CacheSidecarStub(channel, callOptions);
        }
      };
    return CacheSidecarStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static CacheSidecarBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CacheSidecarBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CacheSidecarBlockingStub>() {
        @java.lang.Override
        public CacheSidecarBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CacheSidecarBlockingStub(channel, callOptions);
        }
      };
    return CacheSidecarBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static CacheSidecarFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CacheSidecarFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CacheSidecarFutureStub>() {
        @java.lang.Override
        public CacheSidecarFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CacheSidecarFutureStub(channel, callOptions);
        }
      };
    return CacheSidecarFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * ─────────────────────────────────────────────────────────────────────────────
   *  Cache Sidecar Service
   *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
   * ─────────────────────────────────────────────────────────────────────────────
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * 3-tier read: L1 → L2 → DB
     * </pre>
     */
    default void getBalance(com.banking.cache.grpc.proto.GetBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.GetBalanceResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetBalanceMethod(), responseObserver);
    }

    /**
     * <pre>
     * Compute-in-Cache: tính available balance trong Redis (1 round-trip)
     * </pre>
     */
    default void computeBalance(com.banking.cache.grpc.proto.ComputeBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.ComputeBalanceResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getComputeBalanceMethod(), responseObserver);
    }

    /**
     * <pre>
     * Version-guarded write
     * </pre>
     */
    default void updateBalance(com.banking.cache.grpc.proto.UpdateBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.UpdateBalanceResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateBalanceMethod(), responseObserver);
    }

    /**
     * <pre>
     * Invalidate L1 + L2 (dùng khi CDC event tới)
     * </pre>
     */
    default void invalidate(com.banking.cache.grpc.proto.InvalidateRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.InvalidateResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getInvalidateMethod(), responseObserver);
    }

    /**
     * <pre>
     * Batch get nhiều account cùng lúc (pipeline Redis)
     * </pre>
     */
    default void batchGetBalance(com.banking.cache.grpc.proto.BatchGetBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.BatchGetBalanceResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getBatchGetBalanceMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service CacheSidecar.
   * <pre>
   * ─────────────────────────────────────────────────────────────────────────────
   *  Cache Sidecar Service
   *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
   * ─────────────────────────────────────────────────────────────────────────────
   * </pre>
   */
  public static abstract class CacheSidecarImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return CacheSidecarGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service CacheSidecar.
   * <pre>
   * ─────────────────────────────────────────────────────────────────────────────
   *  Cache Sidecar Service
   *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
   * ─────────────────────────────────────────────────────────────────────────────
   * </pre>
   */
  public static final class CacheSidecarStub
      extends io.grpc.stub.AbstractAsyncStub<CacheSidecarStub> {
    private CacheSidecarStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CacheSidecarStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CacheSidecarStub(channel, callOptions);
    }

    /**
     * <pre>
     * 3-tier read: L1 → L2 → DB
     * </pre>
     */
    public void getBalance(com.banking.cache.grpc.proto.GetBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.GetBalanceResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetBalanceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Compute-in-Cache: tính available balance trong Redis (1 round-trip)
     * </pre>
     */
    public void computeBalance(com.banking.cache.grpc.proto.ComputeBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.ComputeBalanceResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getComputeBalanceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Version-guarded write
     * </pre>
     */
    public void updateBalance(com.banking.cache.grpc.proto.UpdateBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.UpdateBalanceResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateBalanceMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Invalidate L1 + L2 (dùng khi CDC event tới)
     * </pre>
     */
    public void invalidate(com.banking.cache.grpc.proto.InvalidateRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.InvalidateResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getInvalidateMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Batch get nhiều account cùng lúc (pipeline Redis)
     * </pre>
     */
    public void batchGetBalance(com.banking.cache.grpc.proto.BatchGetBalanceRequest request,
        io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.BatchGetBalanceResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getBatchGetBalanceMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service CacheSidecar.
   * <pre>
   * ─────────────────────────────────────────────────────────────────────────────
   *  Cache Sidecar Service
   *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
   * ─────────────────────────────────────────────────────────────────────────────
   * </pre>
   */
  public static final class CacheSidecarBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<CacheSidecarBlockingStub> {
    private CacheSidecarBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CacheSidecarBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CacheSidecarBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 3-tier read: L1 → L2 → DB
     * </pre>
     */
    public com.banking.cache.grpc.proto.GetBalanceResponse getBalance(com.banking.cache.grpc.proto.GetBalanceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetBalanceMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Compute-in-Cache: tính available balance trong Redis (1 round-trip)
     * </pre>
     */
    public com.banking.cache.grpc.proto.ComputeBalanceResponse computeBalance(com.banking.cache.grpc.proto.ComputeBalanceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getComputeBalanceMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Version-guarded write
     * </pre>
     */
    public com.banking.cache.grpc.proto.UpdateBalanceResponse updateBalance(com.banking.cache.grpc.proto.UpdateBalanceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateBalanceMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Invalidate L1 + L2 (dùng khi CDC event tới)
     * </pre>
     */
    public com.banking.cache.grpc.proto.InvalidateResponse invalidate(com.banking.cache.grpc.proto.InvalidateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getInvalidateMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Batch get nhiều account cùng lúc (pipeline Redis)
     * </pre>
     */
    public com.banking.cache.grpc.proto.BatchGetBalanceResponse batchGetBalance(com.banking.cache.grpc.proto.BatchGetBalanceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getBatchGetBalanceMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service CacheSidecar.
   * <pre>
   * ─────────────────────────────────────────────────────────────────────────────
   *  Cache Sidecar Service
   *  Giao tiếp giữa Banking Service và Sidecar qua Unix Domain Socket (localhost)
   * ─────────────────────────────────────────────────────────────────────────────
   * </pre>
   */
  public static final class CacheSidecarFutureStub
      extends io.grpc.stub.AbstractFutureStub<CacheSidecarFutureStub> {
    private CacheSidecarFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CacheSidecarFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CacheSidecarFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 3-tier read: L1 → L2 → DB
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.banking.cache.grpc.proto.GetBalanceResponse> getBalance(
        com.banking.cache.grpc.proto.GetBalanceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetBalanceMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Compute-in-Cache: tính available balance trong Redis (1 round-trip)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.banking.cache.grpc.proto.ComputeBalanceResponse> computeBalance(
        com.banking.cache.grpc.proto.ComputeBalanceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getComputeBalanceMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Version-guarded write
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.banking.cache.grpc.proto.UpdateBalanceResponse> updateBalance(
        com.banking.cache.grpc.proto.UpdateBalanceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateBalanceMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Invalidate L1 + L2 (dùng khi CDC event tới)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.banking.cache.grpc.proto.InvalidateResponse> invalidate(
        com.banking.cache.grpc.proto.InvalidateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getInvalidateMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Batch get nhiều account cùng lúc (pipeline Redis)
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.banking.cache.grpc.proto.BatchGetBalanceResponse> batchGetBalance(
        com.banking.cache.grpc.proto.BatchGetBalanceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getBatchGetBalanceMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_BALANCE = 0;
  private static final int METHODID_COMPUTE_BALANCE = 1;
  private static final int METHODID_UPDATE_BALANCE = 2;
  private static final int METHODID_INVALIDATE = 3;
  private static final int METHODID_BATCH_GET_BALANCE = 4;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_GET_BALANCE:
          serviceImpl.getBalance((com.banking.cache.grpc.proto.GetBalanceRequest) request,
              (io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.GetBalanceResponse>) responseObserver);
          break;
        case METHODID_COMPUTE_BALANCE:
          serviceImpl.computeBalance((com.banking.cache.grpc.proto.ComputeBalanceRequest) request,
              (io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.ComputeBalanceResponse>) responseObserver);
          break;
        case METHODID_UPDATE_BALANCE:
          serviceImpl.updateBalance((com.banking.cache.grpc.proto.UpdateBalanceRequest) request,
              (io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.UpdateBalanceResponse>) responseObserver);
          break;
        case METHODID_INVALIDATE:
          serviceImpl.invalidate((com.banking.cache.grpc.proto.InvalidateRequest) request,
              (io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.InvalidateResponse>) responseObserver);
          break;
        case METHODID_BATCH_GET_BALANCE:
          serviceImpl.batchGetBalance((com.banking.cache.grpc.proto.BatchGetBalanceRequest) request,
              (io.grpc.stub.StreamObserver<com.banking.cache.grpc.proto.BatchGetBalanceResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getGetBalanceMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.banking.cache.grpc.proto.GetBalanceRequest,
              com.banking.cache.grpc.proto.GetBalanceResponse>(
                service, METHODID_GET_BALANCE)))
        .addMethod(
          getComputeBalanceMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.banking.cache.grpc.proto.ComputeBalanceRequest,
              com.banking.cache.grpc.proto.ComputeBalanceResponse>(
                service, METHODID_COMPUTE_BALANCE)))
        .addMethod(
          getUpdateBalanceMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.banking.cache.grpc.proto.UpdateBalanceRequest,
              com.banking.cache.grpc.proto.UpdateBalanceResponse>(
                service, METHODID_UPDATE_BALANCE)))
        .addMethod(
          getInvalidateMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.banking.cache.grpc.proto.InvalidateRequest,
              com.banking.cache.grpc.proto.InvalidateResponse>(
                service, METHODID_INVALIDATE)))
        .addMethod(
          getBatchGetBalanceMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.banking.cache.grpc.proto.BatchGetBalanceRequest,
              com.banking.cache.grpc.proto.BatchGetBalanceResponse>(
                service, METHODID_BATCH_GET_BALANCE)))
        .build();
  }

  private static abstract class CacheSidecarBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    CacheSidecarBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.banking.cache.grpc.proto.CacheSidecarProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("CacheSidecar");
    }
  }

  private static final class CacheSidecarFileDescriptorSupplier
      extends CacheSidecarBaseDescriptorSupplier {
    CacheSidecarFileDescriptorSupplier() {}
  }

  private static final class CacheSidecarMethodDescriptorSupplier
      extends CacheSidecarBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    CacheSidecarMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (CacheSidecarGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new CacheSidecarFileDescriptorSupplier())
              .addMethod(getGetBalanceMethod())
              .addMethod(getComputeBalanceMethod())
              .addMethod(getUpdateBalanceMethod())
              .addMethod(getInvalidateMethod())
              .addMethod(getBatchGetBalanceMethod())
              .build();
        }
      }
    }
    return result;
  }
}
