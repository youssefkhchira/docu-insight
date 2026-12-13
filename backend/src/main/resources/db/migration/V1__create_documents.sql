create table documents (
  id uuid primary key,
  original_filename varchar(255) not null,
  extracted_text text not null,
  summary text not null,
  document_type varchar(120) not null,
  key_points jsonb not null,
  action_items jsonb not null,
  created_at timestamptz not null
);
create index idx_documents_created_at on documents(created_at desc);
