type Props = {
  value: string;
  onChange: (value: string) => void;
  onSubmit: () => void;
};

export default function SearchBar({ value, onChange, onSubmit }: Props) {
  return (
    <div className="input-group input-group-lg marketplace-search">
      <input
        className="form-control"
        placeholder="Search by title or keyword"
        value={value}
        onChange={(event) => onChange(event.target.value)}
        onKeyDown={(event) => event.key === "Enter" && onSubmit()}
      />
      <button className="btn btn-dark px-4" onClick={onSubmit}>
        Search
      </button>
    </div>
  );
}
