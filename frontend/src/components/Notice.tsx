import { useEffect, useState } from "react";
export default function Notice() {
  const [message, setMessage] = useState("");
  useEffect(() => {
    const handler = (event: Event) =>
      setMessage((event as CustomEvent<string>).detail);
    window.addEventListener("notice", handler);
    return () => window.removeEventListener("notice", handler);
  }, []);
  return message ? (
    <div className="notice alert alert-info shadow" role="status">
      {message}
      <button
        aria-label="Dismiss notification"
        className="btn-close ms-3"
        onClick={() => setMessage("")}
      />
    </div>
  ) : null;
}
export function notify(message: string) {
  window.dispatchEvent(new CustomEvent("notice", { detail: message }));
}
