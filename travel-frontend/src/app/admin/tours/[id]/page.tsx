"use client";

import { use, useCallback, useEffect, useState } from "react";
import { Plus } from "lucide-react";
import { tourService } from "@/lib/services/tour-service";
import { TourDetailVm, TourStatus } from "@/lib/types";
import { formatCurrency, formatDateTime } from "@/lib/format";
import { StatusBadge } from "@/components/ui/StatusBadge";
import { Button } from "@/components/ui/Button";
import { useToast } from "@/lib/toast-context";
import { ApiError } from "@/lib/api-client";

const EMPTY_SCHEDULE = {
  departureTime: "",
  arrivalTime: "",
  priceAdult: "",
  priceChild: "",
  totalSeats: "",
  pickupName: "",
  pickupAddress: "",
  pickupTime: "",
  dropoffName: "",
  dropoffAddress: "",
  dropoffTime: "",
  customerNote: "",
};

export default function AdminTourDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const { notify } = useToast();
  const [tour, setTour] = useState<TourDetailVm | null>(null);
  const [status, setStatus] = useState<TourStatus>("DRAFT");
  const [savingStatus, setSavingStatus] = useState(false);
  const [showScheduleForm, setShowScheduleForm] = useState(false);
  const [schedule, setSchedule] = useState(EMPTY_SCHEDULE);
  const [savingSchedule, setSavingSchedule] = useState(false);
  const [editingStopsId, setEditingStopsId] = useState<string | null>(null);
  const [stops, setStops] = useState({
    pickupName: "",
    pickupAddress: "",
    pickupTime: "",
    dropoffName: "",
    dropoffAddress: "",
    dropoffTime: "",
    customerNote: "",
  });
  const [savingStops, setSavingStops] = useState(false);

  const load = useCallback(async () => {
    try {
      const data = await tourService.getById(id);
      setTour(data);
      setStatus(data.status);
    } catch (error) {
      console.warn("Không tìm thấy tour:", error);
    }
  }, [id]);

  useEffect(() => {
    void Promise.resolve().then(load);
  }, [load]);

  async function handleStatusChange(newStatus: TourStatus) {
    if (!tour) return;
    setSavingStatus(true);
    try {
      await tourService.update(id, {
        title: tour.title,
        description: tour.description,
        status: newStatus,
        destinationIds: tour.destinations.map((d) => d.id),
      });
      setStatus(newStatus);
      notify("success", "Đã cập nhật trạng thái tour.");
    } catch (err) {
      if (err instanceof ApiError) notify("error", err.message);
    } finally {
      setSavingStatus(false);
    }
  }

  async function handleAddSchedule(e: React.FormEvent) {
    e.preventDefault();
    if (savingSchedule) return;
    setSavingSchedule(true);
    try {
      await tourService.addSchedule(id, {
        departureTime: schedule.departureTime,
        arrivalTime: schedule.arrivalTime,
        priceAdult: Number(schedule.priceAdult),
        priceChild: Number(schedule.priceChild),
        totalSeats: Number(schedule.totalSeats),
        pickupName: schedule.pickupName.trim(),
        pickupAddress: schedule.pickupAddress.trim(),
        pickupTime: schedule.pickupTime,
        dropoffName: schedule.dropoffName.trim(),
        dropoffAddress: schedule.dropoffAddress.trim(),
        dropoffTime: schedule.dropoffTime,
        customerNote: schedule.customerNote.trim(),
      });
      notify("success", "Đã thêm lịch khởi hành.");
      setShowScheduleForm(false);
      setSchedule({ ...EMPTY_SCHEDULE });
      await load();
    } catch (error) {
      notify(
        "error",
        error instanceof ApiError || error instanceof Error
          ? error.message
          : "Không thể thêm lịch khởi hành. Vui lòng kiểm tra dữ liệu và thử lại."
      );
    } finally {
      setSavingSchedule(false);
    }
  }

  async function handleUpdateStops(event: React.FormEvent) {
    event.preventDefault();
    if (!editingStopsId) return;
    if (savingStops) return;
    setSavingStops(true);
    try {
      await tourService.updateScheduleStops(editingStopsId, stops);
      notify("success", "Đã cập nhật thông tin điểm đón/trả.");
      setEditingStopsId(null);
      await load();
    } catch (error) {
      notify(
        "error",
        error instanceof ApiError || error instanceof Error
          ? error.message
          : "Không thể cập nhật điểm đón/trả. Vui lòng kiểm tra dữ liệu và thử lại."
      );
    } finally {
      setSavingStops(false);
    }
  }

  if (!tour) return <p className="text-ink-soft">Đang tải...</p>;

  return (
    <div className="max-w-2xl">
      <div className="flex items-center gap-3 mb-1">
        <span className="font-mono text-xs text-ink-soft">{tour.code}</span>
        <StatusBadge status={status} />
      </div>
      <h1 className="font-display text-2xl mb-4">{tour.title}</h1>
      <p className="text-sm text-ink-soft mb-6">{tour.description}</p>

      <div className="flex gap-2 mb-8">
        {(["DRAFT", "PUBLISHED", "ARCHIVED"] as TourStatus[]).map((s) => (
          <button
            key={s}
            disabled={savingStatus || s === status}
            onClick={() => handleStatusChange(s)}
            className={`text-xs rounded-full px-3 py-1.5 border transition-colors disabled:opacity-40 ${
              s === status ? "border-teal bg-teal-light text-teal" : "border-line text-ink-soft hover:border-teal"
            }`}
          >
            {s === "DRAFT" ? "Bản nháp" : s === "PUBLISHED" ? "Mở bán" : "Ngừng bán"}
          </button>
        ))}
      </div>

      <div className="flex items-center justify-between mb-3">
        <h2 className="font-medium">Lịch khởi hành</h2>
        <button
          disabled={showScheduleForm || savingSchedule}
          onClick={() => {
            setSchedule({ ...EMPTY_SCHEDULE });
            setShowScheduleForm(true);
          }}
          className="flex items-center gap-1 text-xs text-teal disabled:cursor-not-allowed disabled:opacity-50"
        >
          <Plus size={13} /> Thêm lịch
        </button>
      </div>

      {showScheduleForm && (
        <form onSubmit={handleAddSchedule} className="mb-4 max-h-[calc(100vh-12rem)] space-y-3 overflow-y-auto rounded-xl border border-line bg-white p-4">
          <div className="grid sm:grid-cols-2 gap-3">
            <div>
              <label className="text-xs text-ink-soft mb-1 block">Ngày giờ khởi hành</label>
              <input
                required
                type="datetime-local"
                value={schedule.departureTime}
                onChange={(e) => setSchedule({ ...schedule, departureTime: e.target.value })}
                className="w-full rounded-lg border border-line px-3 py-2 text-sm focus:outline-none focus:border-teal"
              />
            </div>
            <div>
              <label className="text-xs text-ink-soft mb-1 block">Ngày giờ kết thúc</label>
              <input
                required
                type="datetime-local"
                value={schedule.arrivalTime}
                onChange={(e) => setSchedule({ ...schedule, arrivalTime: e.target.value })}
                className="w-full rounded-lg border border-line px-3 py-2 text-sm focus:outline-none focus:border-teal"
              />
            </div>
            <div>
              <label className="text-xs text-ink-soft mb-1 block">Giá người lớn</label>
              <input
                required
                type="number"
                value={schedule.priceAdult}
                onChange={(e) => setSchedule({ ...schedule, priceAdult: e.target.value })}
                className="w-full rounded-lg border border-line px-3 py-2 text-sm focus:outline-none focus:border-teal"
              />
            </div>
            <div>
              <label className="text-xs text-ink-soft mb-1 block">Giá trẻ em</label>
              <input
                required
                type="number"
                value={schedule.priceChild}
                onChange={(e) => setSchedule({ ...schedule, priceChild: e.target.value })}
                className="w-full rounded-lg border border-line px-3 py-2 text-sm focus:outline-none focus:border-teal"
              />
            </div>
            <div>
              <label className="text-xs text-ink-soft mb-1 block">Tổng số chỗ</label>
              <input
                required
                type="number"
                value={schedule.totalSeats}
                onChange={(e) => setSchedule({ ...schedule, totalSeats: e.target.value })}
                className="w-full rounded-lg border border-line px-3 py-2 text-sm focus:outline-none focus:border-teal"
              />
            </div>
            <label className="text-xs text-ink-soft">Tên điểm đón
              <input required value={schedule.pickupName} onChange={(e) => setSchedule({ ...schedule, pickupName: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft">Giờ đón
              <input required type="time" value={schedule.pickupTime} onChange={(e) => setSchedule({ ...schedule, pickupTime: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft sm:col-span-2">Địa chỉ điểm đón
              <input required value={schedule.pickupAddress} onChange={(e) => setSchedule({ ...schedule, pickupAddress: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft">Tên điểm trả
              <input required value={schedule.dropoffName} onChange={(e) => setSchedule({ ...schedule, dropoffName: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft">Giờ trả dự kiến
              <input required type="time" value={schedule.dropoffTime} onChange={(e) => setSchedule({ ...schedule, dropoffTime: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft sm:col-span-2">Địa chỉ điểm trả
              <input required value={schedule.dropoffAddress} onChange={(e) => setSchedule({ ...schedule, dropoffAddress: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
            <label className="text-xs text-ink-soft sm:col-span-2">Ghi chú cho khách
              <textarea rows={2} value={schedule.customerNote} onChange={(e) => setSchedule({ ...schedule, customerNote: e.target.value })} className="mt-1 w-full rounded-lg border border-line px-3 py-2 text-sm" />
            </label>
          </div>
          <div className="sticky bottom-0 flex flex-col-reverse gap-2 border-t border-line bg-white/95 pt-3 sm:flex-row sm:justify-end">
            <Button
              type="button"
              variant="ghost"
              disabled={savingSchedule}
              onClick={() => {
                setShowScheduleForm(false);
                setSchedule({ ...EMPTY_SCHEDULE });
              }}
            >
              Hủy
            </Button>
            <Button type="submit" loading={savingSchedule}>
              Lưu
            </Button>
          </div>
        </form>
      )}

      <div className="space-y-2">
        {tour.schedules.map((s) => (
          <div key={s.id} className="rounded-xl border border-line p-3 text-sm">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <span>{formatDateTime(s.departureTime)}</span>
              <span className="text-ink-soft">{s.availableSeats}/{s.totalSeats} chỗ</span>
              <span className="text-coral">{formatCurrency(s.priceAdult)}</span>
              <button
                type="button"
                onClick={() => {
                  setEditingStopsId(s.id);
                  setStops({
                    pickupName: s.pickupName ?? "",
                    pickupAddress: s.pickupAddress ?? "",
                    pickupTime: s.pickupTime?.slice(0, 5) ?? "",
                    dropoffName: s.dropoffName ?? "",
                    dropoffAddress: s.dropoffAddress ?? "",
                    dropoffTime: s.dropoffTime?.slice(0, 5) ?? "",
                    customerNote: s.customerNote ?? "",
                  });
                }}
                className="text-xs font-semibold text-teal"
              >
                Sửa đón/trả
              </button>
            </div>
            {(s.pickupName || s.dropoffName) && (
              <p className="mt-2 text-xs text-ink-soft">
                Đón: {s.pickupName || "—"} {s.pickupTime ? `(${s.pickupTime.slice(0, 5)})` : ""} · Trả: {s.dropoffName || "—"} {s.dropoffTime ? `(${s.dropoffTime.slice(0, 5)})` : ""}
              </p>
            )}
            {editingStopsId === s.id && (
              <form onSubmit={handleUpdateStops} className="mt-3 grid max-h-[calc(100vh-12rem)] gap-2 overflow-y-auto border-t border-line pt-3 sm:grid-cols-2">
                <input required placeholder="Tên điểm đón" value={stops.pickupName} onChange={(e) => setStops({ ...stops, pickupName: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs" />
                <input required type="time" aria-label="Giờ đón" value={stops.pickupTime} onChange={(e) => setStops({ ...stops, pickupTime: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs" />
                <input required placeholder="Địa chỉ đón" value={stops.pickupAddress} onChange={(e) => setStops({ ...stops, pickupAddress: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs sm:col-span-2" />
                <input required placeholder="Tên điểm trả" value={stops.dropoffName} onChange={(e) => setStops({ ...stops, dropoffName: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs" />
                <input required type="time" aria-label="Giờ trả" value={stops.dropoffTime} onChange={(e) => setStops({ ...stops, dropoffTime: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs" />
                <input required placeholder="Địa chỉ trả" value={stops.dropoffAddress} onChange={(e) => setStops({ ...stops, dropoffAddress: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs sm:col-span-2" />
                <textarea rows={2} placeholder="Ghi chú cho khách" value={stops.customerNote} onChange={(e) => setStops({ ...stops, customerNote: e.target.value })} className="rounded-lg border border-line px-3 py-2 text-xs sm:col-span-2" />
                <div className="sticky bottom-0 flex flex-col-reverse gap-2 bg-white/95 pt-2 sm:col-span-2 sm:flex-row sm:justify-end">
                  <Button type="button" variant="ghost" disabled={savingStops} onClick={() => setEditingStopsId(null)}>Hủy</Button>
                  <Button type="submit" loading={savingStops}>Lưu</Button>
                </div>
              </form>
            )}
          </div>
        ))}
        {tour.schedules.length === 0 && (
          <p className="text-sm text-ink-soft">Chưa có lịch khởi hành nào.</p>
        )}
      </div>
    </div>
  );
}
