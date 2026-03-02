CREATE TABLE IF NOT EXISTS plants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nama VARCHAR(100) NOT NULL,
    path_gambar VARCHAR(255) NOT NULL,
    deskripsi TEXT NOT NULL,
    manfaat TEXT NOT NULL,
    efek_samping TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE genre_musik (
                             id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                             nama VARCHAR(100) NOT NULL,
                             path_gambar VARCHAR(255),
                             deskripsi TEXT,
                             contoh_artis TEXT,
                             asal_usul TEXT,
                             created_at TIMESTAMP NOT NULL,
                             updated_at TIMESTAMP NOT NULL
);