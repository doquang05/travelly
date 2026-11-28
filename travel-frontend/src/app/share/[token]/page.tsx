"use client";

import { use, useEffect, useRef, useState } from "react";
import Link from "next/link";
import { AlertCircle, CalendarDays, Clock3, Hotel, MapPin, Navigation, Radio } from "lucide-react";
import { LocationMap } from "@/components/trip-companion/LocationMap";
import { formatDateTime } from "@/lib/format";
import { bookingService } from "@/lib/services/booking-service";
import { ApiError } from "@/lib/api-client";
import { SharedTripVm } from "@/lib/types";

export default function SharedTripPage({ params }: { params: Promise<{ token: string }> }) {
  const { token } = use(params);
  const [trip, setTrip] = useState<SharedTripVm | null>(null);
  const [loading, setLoading] = useState(true);
  const [linkError, setLinkError] = useState(false);
  const [loadError, setLoadError] = useState<string | null>(null);
  const requestInFlight = useRef(false);

  useEffect(() => {
    let active = true;
    const refresh = async () => {
      if (requestInFlight.current || !active) return;
      requestInFlight.current = true;
      try {
        const sharedTrip = await bookingService.getSharedTrip(token);
        if (active) {
          setTrip(sharedTrip);
          setLinkError(false);
          setLoadError(null);
        }
      } catch (error) {
        if (active) {
          if (error instanceof ApiError && error.status === 404) {
            setLinkError(true);
            setTrip(null);
          } else {
            setLoadError(error instanceof Error ? error.message : "Không thể tải thông tin hành trình.");
          }
        }
      } finally {
        requestInFlight.current = false;
        if (active) setLoading(false);
      }
    };

    void refresh();
    const interval = window.setInterval(() => {
      if (!linkError) void refresh();
    }, 10000);
    return () => {
      active = false;
      window.clearInterval(interval);
    };
  }, [linkError, token]);

  const snapshot = trip?.tripSnapshot;
  const location = trip?.currentLocation;

  return (
    <main className="mx-auto max-w-5xl space-y-6 px-4 py-8 sm:px-6 sm:py-12">
      <header className="rounded-3xl bg-[#0D2B2B] p-6 text-white sm:p-8">
        <p className="text-xs font-bold uppercase tracking-[0.2em] text-[#D4A24C]">Travel Companion</p>
        <h1 className="mt-2 text-2xl font-extrabold sm:text-3xl">Hành trình được chia sẻ</h1>
        <p className="mt-2 text-sm text-stone-200">
          Mã đơn: <span className="font-mono font-bold text-white">{trip?.bookingCode ?? "—"}</span>
        </p>
        <p className="mt-3 flex items-center gap-2 text-xs text-stone-300">
          <Radio size={15} className={location ? "animate-pulse text-emerald-400" : "text-stone-400"} />
          {location ? "Đang nhận vị trí mới mỗi khi người chia sẻ cập nhật." : "Đang chờ vị trí đầu tiên từ người chia sẻ."}
        </p>
      </header>

      {linkError && (
        <div role="alert" className="rounded-2xl border border-amber-200 bg-amber-50 p-6 text-center">
          <AlertCircle className="mx-auto mb-2 text-amber-700" />
          <h2 className="font-bold text-amber-900">Liên kết không còn khả dụng</h2>
          <p className="mt-1 text-sm text-amber-800">Liên kết có thể đã hết hạn hoặc bị người chia sẻ thu hồi.</p>
        </div>
      )}

      {loadError && !linkError && (
        <div role="alert" className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800">
          {loadError}
        </div>
      )}

      {loading && !trip && !linkError && (
        <div className="rounded-2xl border border-[#e7e0d3] bg-white p-8 text-center text-sm text-stone-500">
          Đang tải thông tin được chia sẻ...
        </div>
      )}

      {trip && snapshot && (
        <>
          <section className="grid gap-5 lg:grid-cols-[1.4fr_1fr]">
            <div className="overflow-hidden rounded-3xl border border-[#e7e0d3] bg-white">
              <div className="flex items-start justify-between gap-4 border-b border-[#f5f0e6] p-5 sm:p-6">
                <div>
                  <p className="text-xs font-bold uppercase tracking-wide text-[#E2603F]">{snapshot.tourCode}</p>
                  <h2 className="mt-1 text-xl font-extrabold text-stone-900">{snapshot.tourTitle}</h2>
                </div>
                {location && (
                  <span className="shrink-0 rounded-full bg-emerald-50 px-3 py-1 text-xs font-bold text-emerald-700">
                    GPS đang hoạt động
                  </span>
                )}
              </div>
              <div className="p-3 sm:p-4">
                {location ? (
                  <div className="overflow-hidden rounded-2xl">
                    <LocationMap latitude={location.latitude} longitude={location.longitude} />
                  </div>
                ) : (
                  <div className="flex min-h-72 flex-col items-center justify-center rounded-2xl bg-[#FBF8F2] px-6 text-center">
                    <MapPin size={30} className="mb-3 text-stone-400" />
                    <p className="font-bold text-stone-700">Chưa có vị trí được chia sẻ</p>
                    <p className="mt-1 max-w-sm text-xs leading-5 text-stone-500">
                      Bản đồ sẽ cập nhật sau khi người đi tour cho phép định vị và gửi vị trí.
                    </p>
                  </div>
                )}
              </div>
              {location && (
                <div className="flex flex-col gap-1 border-t border-[#f5f0e6] px-5 py-3 text-xs text-stone-500 sm:flex-row sm:items-center sm:justify-between">
                  <span>Cập nhật lúc {formatDateTime(location.updatedAt)}</span>
                  {location.accuracyMeters != null && (
                    <span>Độ chính xác khoảng {Math.round(location.accuracyMeters)} m</span>
                  )}
                  <a
                    href={`https://www.openstreetmap.org/?mlat=${location.latitude}&mlon=${location.longitude}#map=15/${location.latitude}/${location.longitude}`}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="font-bold text-[#E2603F] hover:underline"
                  >
                    Mở bản đồ lớn
                  </a>
                </div>
              )}
            </div>

            <div className="space-y-4">
              <div className="rounded-3xl border border-[#e7e0d3] bg-white p-5 sm:p-6">
                <h2 className="mb-4 font-extrabold text-stone-900">Thông tin lịch trình</h2>
                <div className="space-y-4">
                  <div className="flex gap-3">
                    <CalendarDays size={18} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <div className="text-sm">
                      <p className="text-xs text-stone-500">Khởi hành</p>
                      <p className="font-semibold text-stone-800">
                        {snapshot.departureTime ? formatDateTime(snapshot.departureTime) : "Chưa có thông tin"}
                      </p>
                      {snapshot.arrivalTime && <p className="mt-1 text-xs text-stone-500">Dự kiến kết thúc: {formatDateTime(snapshot.arrivalTime)}</p>}
                    </div>
                  </div>
                  <div className="flex gap-3">
                    <Navigation size={18} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <div className="text-sm">
                      <p className="text-xs text-stone-500">Điểm đón</p>
                      <p className="font-semibold text-stone-800">{snapshot.pickupName || "Chưa có thông tin"}</p>
                      {snapshot.pickupAddress && <p className="mt-1 text-xs text-stone-600">{snapshot.pickupAddress}</p>}
                      {snapshot.pickupTime && <p className="mt-1 flex items-center gap-1 text-xs text-stone-500"><Clock3 size={13} /> {snapshot.pickupTime.slice(0, 5)}</p>}
                    </div>
                  </div>
                  <div className="flex gap-3">
                    <MapPin size={18} className="mt-0.5 shrink-0 text-[#E2603F]" />
                    <div className="text-sm">
                      <p className="text-xs text-stone-500">Điểm trả dự kiến</p>
                      <p className="font-semibold text-stone-800">{snapshot.dropoffName || "Chưa có thông tin"}</p>
                      {snapshot.dropoffAddress && <p className="mt-1 text-xs text-stone-600">{snapshot.dropoffAddress}</p>}
                      {snapshot.dropoffTime && <p className="mt-1 flex items-center gap-1 text-xs text-stone-500"><Clock3 size={13} /> {snapshot.dropoffTime.slice(0, 5)}</p>}
                    </div>
                  </div>
                  {snapshot.customerNote && (
                    <p className="rounded-xl bg-[#FBF8F2] p-3 text-xs leading-5 text-stone-600">{snapshot.customerNote}</p>
                  )}
                </div>
              </div>

              <div className="rounded-3xl border border-[#e7e0d3] bg-white p-5 sm:p-6">
                <h2 className="mb-3 flex items-center gap-2 font-extrabold text-stone-900">
                  <Hotel size={18} className="text-[#E2603F]" /> Khách sạn lưu trú
                </h2>
                {snapshot.hotel ? (
                  <>
                  <p className="font-bold text-stone-800">{snapshot.hotel.name}</p>
                  <p className="mt-1 text-xs text-stone-600">{snapshot.hotel.address}</p>
                  {snapshot.hotel.starRating > 0 && (
                    <p className="mt-2 text-sm text-amber-600">{"★".repeat(Math.min(snapshot.hotel.starRating, 5))}</p>
                  )}
                  {snapshot.hotel.description && <p className="mt-2 text-xs leading-5 text-stone-600">{snapshot.hotel.description}</p>}
                  {snapshot.hotel.amenities && snapshot.hotel.amenities.length > 0 && (
                    <p className="mt-2 text-xs text-stone-500">Tiện nghi: {snapshot.hotel.amenities.join(", ")}</p>
                  )}
                  </>
                ) : (
                  <p className="text-xs text-stone-500">Snapshot booking không có thông tin khách sạn.</p>
                )}
              </div>

              {snapshot.itineraries && snapshot.itineraries.length > 0 && (
                <div className="rounded-3xl border border-[#e7e0d3] bg-white p-5 sm:p-6">
                  <h2 className="mb-3 font-extrabold text-stone-900">Lịch trình tour</h2>
                  <ol className="space-y-3">
                    {snapshot.itineraries.map((item) => (
                      <li key={item.id} className="border-l-2 border-[#E2603F]/40 pl-3">
                        <p className="text-xs font-bold text-stone-800">
                          Ngày {item.dayNumber}: {item.title}
                        </p>
                        <p className="mt-1 text-xs leading-5 text-stone-600">{item.content}</p>
                      </li>
                    ))}
                  </ol>
                </div>
              )}

              <p className="px-1 text-xs leading-5 text-stone-500">
                Liên kết chỉ hiển thị thông tin hành trình và vị trí đã được chia sẻ. Không hiển thị hành khách, thông tin liên hệ hoặc thanh toán.
                Bản đồ được cung cấp bởi OpenStreetMap và nhận tọa độ để hiển thị vị trí.
              </p>
            </div>
          </section>

          <footer className="flex flex-col gap-2 rounded-2xl border border-[#e7e0d3] bg-white p-4 text-xs text-stone-500 sm:flex-row sm:items-center sm:justify-between">
            <span>Liên kết hết hạn: {formatDateTime(trip.expiresAt)}</span>
            <Link href="/tours" className="font-bold text-[#E2603F] hover:underline">Khám phá thêm tour</Link>
          </footer>
        </>
      )}
    </main>
  );
}
