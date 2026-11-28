"use client";

import { useEffect, useMemo, useState } from "react";
import { Hotel, Pencil, Plus, Search, Star, X } from "lucide-react";
import { useToast } from "@/lib/toast-context";
import { tourService } from "@/lib/services/tour-service";
import { HotelRequest, HotelVm } from "@/lib/types";

type HotelForm = {
  name: string;
  address: string;
  starRating: string;
  phoneNumber: string;
  description: string;
  images: string;
  amenities: string;
};

const EMPTY_FORM: HotelForm = {
  name: "",
  address: "",
  starRating: "3",
  phoneNumber: "",
  description: "",
  images: "",
  amenities: "",
};

const inputClass = "w-full rounded-xl border border-slate-200 bg-slate-50 px-3 py-2.5 text-sm focus:border-teal-500 focus:bg-white focus:outline-none";

function splitLines(value: string) {
  return value.split(/\r?\n/).map((item) => item.trim()).filter(Boolean);
}

export default function AdminHotelsPage() {
  const { notify } = useToast();
  const [hotels, setHotels] = useState<HotelVm[]>([]);
  const [query, setQuery] = useState("");
  const [form, setForm] = useState<HotelForm>(EMPTY_FORM);
  const [editing, setEditing] = useState<HotelVm | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  async function loadHotels() {
    setLoading(true);
    try {
      setHotels(await tourService.listAdminHotels());
    } catch (error) {
      notify("error", error instanceof Error ? error.message : "Không thể tải danh sách khách sạn");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => tourService.listAdminHotels())
      .then((data) => {
        if (active) setHotels(data);
      })
      .catch((error: unknown) => {
        if (active) notify("error", error instanceof Error ? error.message : "Không thể tải danh sách khách sạn");
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [notify]);

  const filtered = useMemo(
    () => hotels.filter((hotel) => hotel.name.toLocaleLowerCase().includes(query.trim().toLocaleLowerCase())),
    [hotels, query]
  );

  function openCreate() {
    setEditing(null);
    setForm(EMPTY_FORM);
    setShowForm(true);
  }

  function openEdit(hotel: HotelVm) {
    setEditing(hotel);
    setForm({
      name: hotel.name,
      address: hotel.address,
      starRating: String(hotel.starRating),
      phoneNumber: hotel.phoneNumber,
      description: hotel.description ?? "",
      images: (hotel.images ?? []).join("\n"),
      amenities: (hotel.amenities ?? []).join("\n"),
    });
    setShowForm(true);
  }

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const images = splitLines(form.images);
    if (images.some((image) => {
      try {
        return !["http:", "https:"].includes(new URL(image).protocol);
      } catch {
        return true;
      }
    })) {
      notify("error", "Mỗi hình ảnh cần là URL http hoặc https hợp lệ.");
      return;
    }

    const payload: HotelRequest = {
      name: form.name.trim(),
      address: form.address.trim(),
      starRating: Number(form.starRating),
      phoneNumber: form.phoneNumber.trim(),
      description: form.description.trim(),
      images,
      amenities: splitLines(form.amenities),
    };

    setSaving(true);
    try {
      if (editing) {
        await tourService.updateHotel(editing.id, payload);
        notify("success", "Đã cập nhật khách sạn.");
      } else {
        await tourService.createHotel(payload);
        notify("success", "Đã thêm khách sạn.");
      }
      setShowForm(false);
      await loadHotels();
    } catch (error) {
      notify("error", error instanceof Error ? error.message : "Không thể lưu khách sạn");
    } finally {
      setSaving(false);
    }
  }

  async function deactivate(hotel: HotelVm) {
    if (!window.confirm(`Ngừng hoạt động khách sạn "${hotel.name}"? Dữ liệu và liên kết tour sẽ được giữ nguyên.`)) return;
    try {
      await tourService.deactivateHotel(hotel.id);
      notify("success", "Khách sạn đã được ngừng hoạt động.");
      await loadHotels();
    } catch (error) {
      notify("error", error instanceof Error ? error.message : "Không thể ngừng hoạt động khách sạn");
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-col gap-4 rounded-3xl border border-slate-200/80 bg-white p-6 shadow-xs sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="mb-1 flex items-center gap-2 text-xs font-bold uppercase tracking-widest text-teal-600">
            <Hotel size={15} /> Quản trị danh mục
          </div>
          <h1 className="text-2xl font-black tracking-tight text-slate-900">Quản lý khách sạn</h1>
          <p className="mt-1 text-xs text-slate-500">Thông tin khách sạn có thể dùng chung cho nhiều tour.</p>
        </div>
        <button onClick={openCreate} className="inline-flex items-center justify-center gap-2 rounded-xl bg-teal-600 px-4 py-3 text-xs font-bold text-white hover:bg-teal-700">
          <Plus size={15} /> Thêm khách sạn
        </button>
      </header>

      <div className="relative max-w-md">
        <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
        <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Tìm theo tên khách sạn..." className={`${inputClass} pl-9`} />
      </div>

      {loading ? (
        <p className="rounded-2xl bg-white p-8 text-center text-sm text-slate-500">Đang tải khách sạn...</p>
      ) : filtered.length === 0 ? (
        <p className="rounded-2xl bg-white p-8 text-center text-sm text-slate-500">Chưa có khách sạn phù hợp.</p>
      ) : (
        <div className="grid gap-4 xl:grid-cols-2">
          {filtered.map((hotel) => (
            <article key={hotel.id} className="overflow-hidden rounded-2xl border border-slate-200/80 bg-white shadow-xs">
              <div className="flex gap-4 p-4">
                {hotel.images?.[0] ? (
                  <img src={hotel.images[0]} alt={hotel.name} className="h-28 w-32 shrink-0 rounded-xl object-cover" />
                ) : (
                  <div className="flex h-28 w-32 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-slate-400"><Hotel /></div>
                )}
                <div className="min-w-0 flex-1">
                  <div className="flex items-start justify-between gap-2">
                    <h2 className="font-bold text-slate-900">{hotel.name}</h2>
                    <span className={`shrink-0 rounded-full px-2 py-1 text-[10px] font-bold ${hotel.active ? "bg-emerald-50 text-emerald-700" : "bg-slate-100 text-slate-500"}`}>
                      {hotel.active ? "Đang hoạt động" : "Ngừng hoạt động"}
                    </span>
                  </div>
                  <div className="mt-1 flex items-center gap-1 text-xs font-semibold text-amber-600">
                    {Array.from({ length: hotel.starRating }).map((_, index) => <Star key={index} size={12} fill="currentColor" />)}
                    <span className="ml-1">{hotel.starRating} sao</span>
                  </div>
                  <p className="mt-2 line-clamp-2 text-xs text-slate-500">{hotel.address}</p>
                  <p className="mt-1 text-xs text-slate-500">{hotel.phoneNumber}</p>
                </div>
              </div>
              {hotel.description && <p className="px-4 pb-3 text-xs leading-5 text-slate-600">{hotel.description}</p>}
              {!!hotel.amenities?.length && <p className="px-4 pb-3 text-xs text-slate-500">Tiện nghi: {hotel.amenities.join(", ")}</p>}
              <div className="flex justify-end gap-2 border-t border-slate-100 px-4 py-3">
                <button onClick={() => openEdit(hotel)} className="inline-flex items-center gap-1 rounded-lg border border-slate-200 px-3 py-1.5 text-xs font-semibold text-slate-700 hover:bg-slate-50">
                  <Pencil size={12} /> Sửa
                </button>
                {hotel.active && <button onClick={() => void deactivate(hotel)} className="rounded-lg border border-rose-200 px-3 py-1.5 text-xs font-semibold text-rose-700 hover:bg-rose-50">Ngừng hoạt động</button>}
              </div>
            </article>
          ))}
        </div>
      )}

      {showForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4">
          <form onSubmit={submit} className="max-h-[92vh] w-full max-w-2xl space-y-4 overflow-y-auto rounded-3xl bg-white p-6 shadow-2xl">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <h2 className="text-lg font-extrabold text-slate-900">{editing ? "Chỉnh sửa khách sạn" : "Thêm khách sạn"}</h2>
              <button type="button" onClick={() => setShowForm(false)} aria-label="Đóng"><X size={18} /></button>
            </div>
            <div className="grid gap-3 sm:grid-cols-2">
              <label className="text-xs font-semibold text-slate-700">Tên khách sạn<input required maxLength={200} value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} className={`${inputClass} mt-1`} /></label>
              <label className="text-xs font-semibold text-slate-700">Hạng sao<select required value={form.starRating} onChange={(event) => setForm({ ...form, starRating: event.target.value })} className={`${inputClass} mt-1`}>{[2, 3, 4, 5].map((star) => <option key={star} value={star}>{star} sao</option>)}</select></label>
              <label className="text-xs font-semibold text-slate-700 sm:col-span-2">Địa chỉ<input required maxLength={500} value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} className={`${inputClass} mt-1`} /></label>
              <label className="text-xs font-semibold text-slate-700">Số điện thoại<input required type="tel" pattern="[0-9+() .-]{7,30}" value={form.phoneNumber} onChange={(event) => setForm({ ...form, phoneNumber: event.target.value })} className={`${inputClass} mt-1`} /></label>
              <label className="text-xs font-semibold text-slate-700 sm:col-span-2">Mô tả<textarea rows={3} maxLength={5000} value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} className={`${inputClass} mt-1`} /></label>
              <label className="text-xs font-semibold text-slate-700">URL hình ảnh (mỗi dòng một URL)<textarea rows={3} value={form.images} onChange={(event) => setForm({ ...form, images: event.target.value })} placeholder="https://..." className={`${inputClass} mt-1 font-mono`} /></label>
              <label className="text-xs font-semibold text-slate-700">Tiện nghi (mỗi dòng một mục)<textarea rows={3} value={form.amenities} onChange={(event) => setForm({ ...form, amenities: event.target.value })} placeholder={"Wi-Fi\nHồ bơi"} className={`${inputClass} mt-1`} /></label>
            </div>
            <p className="text-[11px] text-slate-500">Hệ thống hiện lưu URL hình ảnh; chưa cấu hình dịch vụ upload tệp.</p>
            <div className="flex justify-end gap-2 border-t border-slate-100 pt-4">
              <button type="button" onClick={() => setShowForm(false)} className="rounded-xl bg-slate-100 px-4 py-2.5 text-xs font-semibold text-slate-700">Hủy</button>
              <button disabled={saving} className="rounded-xl bg-teal-600 px-5 py-2.5 text-xs font-bold text-white disabled:opacity-50">{saving ? "Đang lưu..." : "Lưu khách sạn"}</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
