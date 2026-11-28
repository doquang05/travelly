"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import Link from "next/link";
import {
  CalendarDays,
  Check,
  Copy,
  ExternalLink,
  LoaderCircle,
  MapPin,
  Navigation,
  Radio,
  ShieldCheck,
  Square,
} from "lucide-react";
import { useAuth } from "@/lib/auth-context";
import { bookingService } from "@/lib/services/booking-service";
import { useToast } from "@/lib/toast-context";
import { BookingVm, LocationShareStatusVm } from "@/lib/types";
import { formatDateTime } from "@/lib/format";

interface ShareState {
  active: boolean;
  shareUrl?: string;
  expiresAt?: string | null;
  tracking?: boolean;
}

function getErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : "Không thể hoàn thành thao tác chia sẻ vị trí.";
}

function currentTimeMillis(): number {
  return Date.now();
}

function isUpcoming(booking: BookingVm): boolean {
  const departureTime = booking.tripSnapshot?.departureTime;
  return booking.status === "CONFIRMED" && Boolean(departureTime)
    && new Date(departureTime as string).getTime() > currentTimeMillis();
}

function toLocationPayload(position: GeolocationPosition) {
  return {
    latitude: position.coords.latitude,
    longitude: position.coords.longitude,
    accuracyMeters: position.coords.accuracy,
  };
}

export default function MyTripsPage() {
  const { user, isAuthenticated, isLoading: isAuthLoading } = useAuth();
  const { notify } = useToast();
  const [bookings, setBookings] = useState<BookingVm[] | null>(null);
  const [shareStates, setShareStates] = useState<Record<string, ShareState>>({});
  const [starting, setStarting] = useState<Record<string, boolean>>({});
  const [stopping, setStopping] = useState<Record<string, boolean>>({});
  const [copiedBookingId, setCopiedBookingId] = useState<string | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);
  const watchers = useRef(new Map<string, number>());
  const lastSentAt = useRef(new Map<string, number>());

  const loadTrips = useCallback(async () => {
    if (!user?.userId) {
      return;
    }

    try {
      const response = await bookingService.getMyTripBookings();
      setLoadError(null);
      setBookings(response.content);

      const eligibleBookings = response.content.filter((booking) => booking.status === "CONFIRMED");
      const statuses = await Promise.allSettled(
        eligibleBookings.map(async (booking) => ({
          bookingId: booking.bookingId,
          status: await bookingService.getLocationShareStatus(booking.bookingId),
        }))
      );
      const nextShareStates: Record<string, ShareState> = {};
      let failedStatusCount = 0;
      statuses.forEach((result) => {
        if (result.status === "fulfilled") {
          const status: LocationShareStatusVm = result.value.status;
          if (status.active) {
            nextShareStates[result.value.bookingId] = {
              active: true,
              expiresAt: status.expiresAt,
              tracking: false,
            };
          }
        } else {
          failedStatusCount += 1;
        }
      });
      setShareStates(nextShareStates);
      if (failedStatusCount > 0) {
        notify("error", "Không thể tải trạng thái chia sẻ vị trí của một số hành trình.");
      }
    } catch (error) {
      setLoadError(getErrorMessage(error));
      setBookings([]);
    }
  }, [notify, user?.userId]);

  useEffect(() => {
    if (!isAuthLoading) {
      void Promise.resolve().then(loadTrips);
    }
  }, [isAuthLoading, loadTrips]);

  useEffect(() => () => {
    if (typeof navigator !== "undefined" && navigator.geolocation) {
      watchers.current.forEach((watchId) => navigator.geolocation.clearWatch(watchId));
    }
    watchers.current.clear();
  }, []);

  function stopWatching(bookingId: string) {
    const watchId = watchers.current.get(bookingId);
    if (watchId !== undefined && navigator.geolocation) {
      navigator.geolocation.clearWatch(watchId);
    }
    watchers.current.delete(bookingId);
    lastSentAt.current.delete(bookingId);
  }

  function requestCurrentPosition(): Promise<GeolocationPosition> {
    return new Promise((resolve, reject) => {
      if (!navigator.geolocation) {
        reject(new Error("Trình duyệt này không hỗ trợ chia sẻ vị trí."));
        return;
      }
      navigator.geolocation.getCurrentPosition(
        resolve,
        (error) => reject(new Error(
          error.code === error.PERMISSION_DENIED
            ? "Bạn cần cho phép truy cập vị trí để bắt đầu chia sẻ."
            : "Không thể lấy vị trí hiện tại. Vui lòng kiểm tra GPS và thử lại."
        )),
        { enableHighAccuracy: true, maximumAge: 10000, timeout: 20000 }
      );
    });
  }

  async function handleStartSharing(booking: BookingVm) {
    setStarting((current) => ({ ...current, [booking.bookingId]: true }));
    try {
      const initialPosition = await requestCurrentPosition();
      const share = await bookingService.createLocationShare(booking.bookingId);
      try {
        await bookingService.updateLocation(booking.bookingId, toLocationPayload(initialPosition));
      } catch (error) {
        try {
          await bookingService.revokeLocationShare(booking.bookingId);
        } catch (revokeError) {
          notify("error", `Không thể thu hồi liên kết vừa tạo: ${getErrorMessage(revokeError)}`);
        }
        throw error;
      }

      const shareUrl = `${window.location.origin}/share/${share.token}`;
      setShareStates((current) => ({
        ...current,
        [booking.bookingId]: { active: true, shareUrl, expiresAt: share.expiresAt, tracking: false },
      }));
      lastSentAt.current.set(booking.bookingId, currentTimeMillis());
      const watchId = navigator.geolocation.watchPosition(
        (position) => {
          const now = currentTimeMillis();
          const lastSent = lastSentAt.current.get(booking.bookingId) ?? 0;
          if (now - lastSent < 10000) return;
          lastSentAt.current.set(booking.bookingId, now);
          bookingService.updateLocation(booking.bookingId, toLocationPayload(position)).catch((error) => {
            stopWatching(booking.bookingId);
            setShareStates((current) => ({
              ...current,
              [booking.bookingId]: { ...current[booking.bookingId], tracking: false },
            }));
            notify("error", `Không thể cập nhật vị trí trực tiếp: ${getErrorMessage(error)}`);
          });
        },
        (error) => {
          stopWatching(booking.bookingId);
          setShareStates((current) => ({
            ...current,
            [booking.bookingId]: { ...current[booking.bookingId], tracking: false },
          }));
          notify(
            "error",
            error.code === error.PERMISSION_DENIED
              ? "Quyền truy cập vị trí đã bị tắt. Liên kết vẫn hoạt động nhưng sẽ không nhận vị trí mới."
              : "Không thể đọc vị trí mới. Liên kết vẫn hoạt động nhưng sẽ không nhận vị trí mới."
          );
        },
        { enableHighAccuracy: true, maximumAge: 10000, timeout: 20000 }
      );
      watchers.current.set(booking.bookingId, watchId);
      setShareStates((current) => ({
        ...current,
        [booking.bookingId]: { ...current[booking.bookingId], tracking: true },
      }));
      notify("success", "Đã bật chia sẻ vị trí. Liên kết sẽ hết hạn sau 24 giờ.");
    } catch (error) {
      notify("error", getErrorMessage(error));
    } finally {
      setStarting((current) => ({ ...current, [booking.bookingId]: false }));
    }
  }

  async function handleStopSharing(bookingId: string) {
    stopWatching(bookingId);
    setStopping((current) => ({ ...current, [bookingId]: true }));
    try {
      await bookingService.revokeLocationShare(bookingId);
      setShareStates((current) => ({ ...current, [bookingId]: { active: false, tracking: false } }));
      notify("success", "Đã thu hồi liên kết và xóa vị trí đã chia sẻ.");
    } catch (error) {
      notify("error", `Không thể thu hồi liên kết chia sẻ: ${getErrorMessage(error)}`);
    } finally {
      setStopping((current) => ({ ...current, [bookingId]: false }));
    }
  }

  async function handleCopyLink(bookingId: string, shareUrl: string) {
    try {
      await navigator.clipboard.writeText(shareUrl);
      setCopiedBookingId(bookingId);
      window.setTimeout(() => setCopiedBookingId(null), 2000);
    } catch {
      notify("error", "Không thể sao chép liên kết. Vui lòng sao chép thủ công.");
    }
  }

  if (!isAuthLoading && !isAuthenticated) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-20 text-center">
        <h1 className="text-2xl font-bold text-stone-900">Đăng nhập để xem hành trình</h1>
        <Link href="/login" className="mt-4 inline-flex rounded-xl bg-[#E2603F] px-5 py-3 text-sm font-bold text-white">
          Đăng nhập
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl space-y-8 px-4 py-10 sm:px-6">
      <header className="space-y-2">
        <p className="text-xs font-bold uppercase tracking-widest text-[#E2603F]">Travel Companion</p>
        <h1 className="text-3xl font-extrabold tracking-tight text-stone-900">Hành trình của tôi</h1>
        <p className="max-w-3xl text-sm leading-6 text-stone-600">
          Chỉ chia sẻ vị trí khi bạn chủ động bật. Mỗi liên kết có hiệu lực tối đa 24 giờ và có thể thu hồi bất cứ lúc nào.
        </p>
      </header>

      {bookings === null && (
        <div className="rounded-2xl border border-[#e7e0d3] bg-white p-8 text-center text-sm text-stone-500">
          <LoaderCircle className="mx-auto mb-2 animate-spin" />
          Đang tải hành trình...
        </div>
      )}

      {loadError && (
        <div role="alert" className="rounded-2xl border border-rose-200 bg-rose-50 p-5 text-sm text-rose-800">
          <p>{loadError}</p>
          <button onClick={() => void loadTrips()} className="mt-3 font-bold underline">Thử tải lại</button>
        </div>
      )}

      {bookings?.length === 0 && !loadError && (
        <div className="rounded-3xl border border-[#e7e0d3] bg-white px-6 py-16 text-center">
          <MapPin className="mx-auto mb-3 text-stone-400" size={32} />
          <p className="font-bold text-stone-800">Bạn chưa có hành trình nào.</p>
          <Link href="/tours" className="mt-4 inline-flex rounded-xl bg-[#E2603F] px-5 py-2.5 text-sm font-bold text-white">
            Khám phá tour
          </Link>
        </div>
      )}

      <div className="space-y-5">
        {bookings?.map((booking) => {
          const snapshot = booking.tripSnapshot;
          const shareState = shareStates[booking.bookingId];
          const canStart = isUpcoming(booking);
          const isStarting = Boolean(starting[booking.bookingId]);
          const isStopping = Boolean(stopping[booking.bookingId]);

          return (
            <article key={booking.bookingId} className="overflow-hidden rounded-3xl border border-[#e7e0d3] bg-white shadow-sm">
              <div className="space-y-5 p-5 sm:p-7">
                <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                  <div>
                    <p className="font-mono text-xs font-bold text-[#E2603F]">{booking.bookingCode}</p>
                    <h2 className="mt-1 text-xl font-extrabold text-stone-900">
                      {snapshot?.tourTitle ?? "Thông tin hành trình chưa có"}
                    </h2>
                    {snapshot?.tourCode && <p className="mt-1 text-xs text-stone-500">Mã tour: {snapshot.tourCode}</p>}
                  </div>
                  <span className={`w-fit rounded-full px-3 py-1 text-xs font-bold ${
                    booking.status === "CONFIRMED" ? "bg-emerald-50 text-emerald-700" : "bg-stone-100 text-stone-600"
                  }`}>
                    {booking.status === "CONFIRMED" ? "Đã xác nhận" : booking.status}
                  </span>
                </div>

                <div className="grid gap-3 rounded-2xl bg-[#FBF8F2] p-4 sm:grid-cols-2">
                  <p className="flex items-start gap-2 text-sm text-stone-700">
                    <CalendarDays size={17} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <span>
                      <span className="block text-xs text-stone-500">Khởi hành</span>
                      {snapshot?.departureTime ? formatDateTime(snapshot.departureTime) : "Chưa có thông tin"}
                    </span>
                  </p>
                  <p className="flex items-start gap-2 text-sm text-stone-700">
                    <Navigation size={17} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <span>
                      <span className="block text-xs text-stone-500">Điểm đón</span>
                      {snapshot?.pickupName || "Chưa có thông tin"}
                      {snapshot?.pickupTime ? ` · ${snapshot.pickupTime.slice(0, 5)}` : ""}
                    </span>
                  </p>
                  <p className="flex items-start gap-2 text-sm text-stone-700">
                    <MapPin size={17} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <span>
                      <span className="block text-xs text-stone-500">Điểm trả</span>
                      {snapshot?.dropoffName || "Chưa có thông tin"}
                      {snapshot?.dropoffTime ? ` · ${snapshot.dropoffTime.slice(0, 5)}` : ""}
                    </span>
                  </p>
                  <p className="flex items-start gap-2 text-sm text-stone-700">
                    <ShieldCheck size={17} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <span>
                      <span className="block text-xs text-stone-500">Lưu trú</span>
                      {snapshot?.hotel?.name ?? "Thông tin khách sạn chưa được lưu"}
                    </span>
                  </p>
                </div>

                {shareState?.active ? (
                  <div className="space-y-3 rounded-2xl border border-emerald-200 bg-emerald-50/60 p-4">
                    <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                      <p className="flex items-center gap-2 text-sm font-bold text-emerald-800">
                        <Radio size={17} className="animate-pulse" />
                        {shareState.tracking
                          ? "Đang phát vị trí trực tiếp"
                          : "Liên kết đang hoạt động, GPS chưa được theo dõi trên thiết bị này"}
                      </p>
                      {shareState.expiresAt && (
                        <span className="text-xs text-stone-600">Hết hạn: {formatDateTime(shareState.expiresAt)}</span>
                      )}
                    </div>
                    {shareState.shareUrl ? (
                      <div className="flex flex-col gap-2 sm:flex-row">
                        <input
                          readOnly
                          value={shareState.shareUrl}
                          aria-label="Liên kết chia sẻ vị trí"
                          className="min-w-0 flex-1 rounded-xl border border-emerald-200 bg-white px-3 py-2 text-xs text-stone-700"
                        />
                        <button
                          onClick={() => void handleCopyLink(booking.bookingId, shareState.shareUrl as string)}
                          className="inline-flex items-center justify-center gap-2 rounded-xl border border-emerald-300 bg-white px-4 py-2 text-sm font-bold text-emerald-800"
                        >
                          {copiedBookingId === booking.bookingId ? <Check size={16} /> : <Copy size={16} />}
                          {copiedBookingId === booking.bookingId ? "Đã sao chép" : "Sao chép"}
                        </button>
                        <a
                          href={shareState.shareUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="inline-flex items-center justify-center gap-2 rounded-xl border border-emerald-300 bg-white px-4 py-2 text-sm font-bold text-emerald-800"
                        >
                          <ExternalLink size={16} /> Mở
                        </a>
                      </div>
                    ) : (
                      <p className="text-xs leading-5 text-stone-600">
                        Liên kết cũ không được lưu trên thiết bị này. Bạn có thể tạo liên kết mới hoặc thu hồi liên kết đang hoạt động.
                      </p>
                    )}
                    {canStart && !shareState.tracking && (
                      <button
                        disabled={isStarting}
                        onClick={() => void handleStartSharing(booking)}
                        className="inline-flex items-center gap-2 rounded-xl bg-[#0D2B2B] px-4 py-2 text-sm font-bold text-white disabled:opacity-60"
                      >
                        {isStarting ? <LoaderCircle size={16} className="animate-spin" /> : <Radio size={16} />}
                        {shareState.shareUrl ? "Bật lại GPS và tạo liên kết mới" : "Tạo liên kết mới"}
                      </button>
                    )}
                    <button
                      disabled={isStopping}
                      onClick={() => void handleStopSharing(booking.bookingId)}
                      className="inline-flex items-center gap-2 rounded-xl bg-rose-600 px-4 py-2 text-sm font-bold text-white disabled:opacity-60"
                    >
                      {isStopping ? <LoaderCircle size={16} className="animate-spin" /> : <Square size={14} />}
                      Dừng và thu hồi chia sẻ
                    </button>
                  </div>
                ) : canStart ? (
                  <button
                    disabled={isStarting}
                    onClick={() => void handleStartSharing(booking)}
                    className="inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#0D2B2B] px-4 py-3 text-sm font-bold text-white transition-colors hover:bg-[#123A3A] disabled:cursor-not-allowed disabled:opacity-60 sm:w-auto"
                  >
                    {isStarting ? <LoaderCircle size={17} className="animate-spin" /> : <Radio size={17} />}
                    Bật chia sẻ vị trí
                  </button>
                ) : (
                  <p className="text-xs leading-5 text-stone-500">
                    Chia sẻ vị trí khả dụng cho đơn đã xác nhận trước giờ khởi hành. Hành trình cũ chưa có snapshot sẽ không hiển thị dữ liệu hiện tại thay thế.
                  </p>
                )}
              </div>
            </article>
          );
        })}
      </div>
    </div>
  );
}
