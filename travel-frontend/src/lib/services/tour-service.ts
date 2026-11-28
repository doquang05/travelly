import { apiClient, unwrap } from "../api-client";
import {
  ApiResponse,
  CreateDestinationRequest,
  CreateScheduleRequest,
  CreateTourRequest,
  DestinationVm,
  HotelRequest,
  HotelVm,
  PageResponse,
  TourDetailVm,
  TourScheduleVm,
  TourSearchCriteria,
  TourVm,
  UpdateDestinationRequest,
  UpdateTourRequest,
  UpdateScheduleStopsRequest,
} from "../types";

export const tourService = {
  search: (criteria: TourSearchCriteria): Promise<PageResponse<TourVm>> =>
    unwrap<PageResponse<TourVm>>(
      apiClient.get<ApiResponse<PageResponse<TourVm>>>("/api/v1/tours", {
        params: criteria,
      })
    ),

  getById: (id: string): Promise<TourDetailVm> =>
    unwrap<TourDetailVm>(
      apiClient.get<ApiResponse<TourDetailVm>>(`/api/v1/tours/${id}`)
    ),

  create: (payload: CreateTourRequest): Promise<TourDetailVm> =>
    unwrap<TourDetailVm>(
      apiClient.post<ApiResponse<TourDetailVm>>("/api/v1/tours", payload)
    ),

  update: (id: string, payload: UpdateTourRequest): Promise<TourDetailVm> =>
    unwrap<TourDetailVm>(
      apiClient.put<ApiResponse<TourDetailVm>>(`/api/v1/tours/${id}`, payload)
    ),

  delete: (id: string): Promise<void> =>
    unwrap<void>(apiClient.delete<ApiResponse<void>>(`/api/v1/tours/${id}`)),

  addSchedule: (tourId: string, payload: CreateScheduleRequest): Promise<TourScheduleVm> =>
    unwrap<TourScheduleVm>(
      apiClient.post<ApiResponse<TourScheduleVm>>(
        `/api/v1/tours/${tourId}/schedules`,
        payload
      )
    ),

  updateScheduleStops: (scheduleId: string, payload: UpdateScheduleStopsRequest): Promise<TourScheduleVm> =>
    unwrap<TourScheduleVm>(
      apiClient.put<ApiResponse<TourScheduleVm>>(
        `/api/v1/tours/schedules/${scheduleId}/stops`,
        payload
      )
    ),

  assignHotel: (tourId: string, hotelId: string | null): Promise<TourDetailVm> =>
    unwrap<TourDetailVm>(
      apiClient.put<ApiResponse<TourDetailVm>>(`/api/v1/tours/${tourId}/hotel`, { hotelId })
    ),

  listHotels: (keyword?: string): Promise<HotelVm[]> =>
    unwrap<HotelVm[]>(
      apiClient.get<ApiResponse<HotelVm[]>>("/api/v1/hotels", { params: { keyword } })
    ),

  listAdminHotels: (keyword?: string): Promise<HotelVm[]> =>
    unwrap<HotelVm[]>(
      apiClient.get<ApiResponse<HotelVm[]>>("/api/v1/hotels/admin", { params: { keyword } })
    ),

  getHotel: (id: string): Promise<HotelVm> =>
    unwrap<HotelVm>(apiClient.get<ApiResponse<HotelVm>>(`/api/v1/hotels/${id}`)),

  createHotel: (payload: HotelRequest): Promise<HotelVm> =>
    unwrap<HotelVm>(apiClient.post<ApiResponse<HotelVm>>("/api/v1/hotels", payload)),

  updateHotel: (id: string, payload: HotelRequest): Promise<HotelVm> =>
    unwrap<HotelVm>(apiClient.put<ApiResponse<HotelVm>>(`/api/v1/hotels/${id}`, payload)),

  deactivateHotel: (id: string): Promise<HotelVm> =>
    unwrap<HotelVm>(apiClient.delete<ApiResponse<HotelVm>>(`/api/v1/hotels/${id}`)),

  listDestinations: (): Promise<DestinationVm[]> =>
    unwrap<DestinationVm[]>(
      apiClient.get<ApiResponse<DestinationVm[]>>("/api/v1/destinations")
    ),

  createDestination: (payload: CreateDestinationRequest): Promise<DestinationVm> =>
    unwrap<DestinationVm>(
      apiClient.post<ApiResponse<DestinationVm>>("/api/v1/destinations", payload)
    ),

  updateDestination: (id: string, payload: UpdateDestinationRequest): Promise<DestinationVm> =>
    unwrap<DestinationVm>(
      apiClient.put<ApiResponse<DestinationVm>>(`/api/v1/destinations/${id}`, payload)
    ),

  deleteDestination: (id: string): Promise<void> =>
    unwrap<void>(
      apiClient.delete<ApiResponse<void>>(`/api/v1/destinations/${id}`)
    ),
};
