import { apiClient, unwrap } from "../api-client";
import {
  ApiResponse,
  BookingDetailVm,
  BookingVm,
  CancelBookingRequest,
  CreateBookingRequest,
  LocationShareCreatedVm,
  LocationShareStatusVm,
  PageResponse,
  SharedTripVm,
  UpdateLocationRequest,
} from "../types";

export const bookingService = {
  create: (payload: CreateBookingRequest): Promise<BookingDetailVm> =>
    unwrap<BookingDetailVm>(
      apiClient.post<ApiResponse<BookingDetailVm>>("/api/v1/bookings", payload)
    ),

  cancel: (id: string, payload: CancelBookingRequest): Promise<BookingDetailVm> =>
    unwrap<BookingDetailVm>(
      apiClient.post<ApiResponse<BookingDetailVm>>(`/api/v1/bookings/${id}/cancel`, payload)
    ),

  getById: (id: string): Promise<BookingDetailVm> =>
    unwrap<BookingDetailVm>(
      apiClient.get<ApiResponse<BookingDetailVm>>(`/api/v1/bookings/${id}`)
    ),

  getMyBookings: (page = 0, size = 10): Promise<PageResponse<BookingDetailVm>> =>
    unwrap<PageResponse<BookingDetailVm>>(
      apiClient.get<ApiResponse<PageResponse<BookingDetailVm>>>("/api/v1/bookings/my-bookings", {
        params: { page, size },
      })
    ),

  getMyTripBookings: (page = 0, size = 20): Promise<PageResponse<BookingVm>> =>
    unwrap<PageResponse<BookingVm>>(
      apiClient.get<ApiResponse<PageResponse<BookingVm>>>("/api/v1/bookings/my-bookings", {
        params: { page, size },
      })
    ),

  createLocationShare: (bookingId: string): Promise<LocationShareCreatedVm> =>
    unwrap<LocationShareCreatedVm>(
      apiClient.post<ApiResponse<LocationShareCreatedVm>>(`/api/v1/bookings/${bookingId}/location-share`)
    ),

  getLocationShareStatus: (bookingId: string): Promise<LocationShareStatusVm> =>
    unwrap<LocationShareStatusVm>(
      apiClient.get<ApiResponse<LocationShareStatusVm>>(`/api/v1/bookings/${bookingId}/location-share`)
    ),

  revokeLocationShare: (bookingId: string): Promise<void> =>
    unwrap<void>(apiClient.delete<ApiResponse<void>>(`/api/v1/bookings/${bookingId}/location-share`)),

  updateLocation: (bookingId: string, payload: UpdateLocationRequest): Promise<void> =>
    unwrap<void>(apiClient.put<ApiResponse<void>>(`/api/v1/bookings/${bookingId}/location`, payload)),

  getSharedTrip: (token: string): Promise<SharedTripVm> =>
    unwrap<SharedTripVm>(
      apiClient.get<ApiResponse<SharedTripVm>>("/api/v1/bookings/location-share", {
        headers: { "X-Trip-Share-Token": token },
      })
    ),

  getAllBookings: (): Promise<BookingDetailVm[]> =>
    unwrap<BookingDetailVm[]>(
      apiClient.get<ApiResponse<BookingDetailVm[]>>("/api/v1/bookings/admin/all")
    ),
};
