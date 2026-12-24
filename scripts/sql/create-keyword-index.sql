CREATE INDEX IF NOT EXISTS idx_vector_store_content_fts
ON public.vector_store
USING GIN (to_tsvector('english', content));
