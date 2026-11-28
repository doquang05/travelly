"use client";

interface LocationMapProps {
  latitude: number;
  longitude: number;
}

export function LocationMap({ latitude, longitude }: LocationMapProps) {
  const delta = 0.015;
  const bounds = [
    longitude - delta,
    latitude - delta,
    longitude + delta,
    latitude + delta,
  ]
    .map((coordinate) => coordinate.toFixed(6))
    .join(",");
  const mapUrl = `https://www.openstreetmap.org/export/embed.html?bbox=${bounds}&layer=mapnik&marker=${latitude}%2C${longitude}`;

  return (
    <iframe
      title="Bản đồ vị trí hiện tại"
      src={mapUrl}
      referrerPolicy="no-referrer"
      loading="lazy"
      className="h-full min-h-72 w-full rounded-2xl border-0"
    />
  );
}
