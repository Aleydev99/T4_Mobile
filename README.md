# StudentContactApp
NAMA: M. Ali Abidillah Khotami

NIM: F1D02310073

## Deskripsi Singkat
StudentContactApp adalah aplikasi yang dirancang untuk menyederhanakan siklus pengelolaan informasi mahasiswa. Aplikasi ini memfasilitasi pengguna untuk melakukan otorisasi keamanan, pencarian data secara real-time, serta manajemen profil yang dinamis. Fitur lainnya ialah menyematkan catatan khusus di setiap profil mahasiswa, menjadikannya asisten administrasi yang andal untuk menjaga akurasi dan keterpusatan data kontak akademik.

## Screenshots
1. Halaman Login <img width="300" height="600" alt="login" src="https://github.com/user-attachments/assets/32ce0a4f-5966-44cd-beed-8f6881f3b374" />
3. Halaman Daftar Mahasiswa<img width="300" height="600" alt="daftar" src="https://github.com/user-attachments/assets/77c5d232-1a7e-4100-acd8-c0a9546678de" />
5. Halaman Detail Mahasiswa<img width="300" height="600" alt="Screenshot_20260505_222231" src="https://github.com/user-attachments/assets/ae33a283-bb07-427a-bc73-b2f3774984d2" />
7. Halaman Form Tambah/Edit Mahasiswa<img width="300" height="600" alt="tambah" src="https://github.com/user-attachments/assets/9e1fcc59-0777-4b9b-a74c-4610c0cb6b0b" />

## Metode Penyimpanan
- **SharedPreferences**: untuk status login, remember me, dark mode.
- **Internal Storage**: untuk catatan teks per mahasiswa.
- **Room Database**: untuk data mahasiswa (Nama, NIM, Prodi, dll).

## Kendala yang Dihadapi
- Gradle error >  hapus konfigurasi aplikasi di build.gradle.kt
- Module Not Specified > ulang Run Configuration manual memilih modul :app.
