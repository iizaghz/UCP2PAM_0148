require('dotenv').config();

const { db } = require('../models');
const AuthService = require('../services/auth.service');

async function seed() {
    try {
        await db.sequelize.authenticate();
        await db.sequelize.sync();

        const existingAccount = await db.Account.findOne({
            where: {
                email: 'admin@ternakku.com'
            }
        });

        if (!existingAccount) {
            await AuthService.register({
                username: 'admin',
                email: 'admin@ternakku.com',
                password: 'Admin123'
            });

            console.log('Akun berhasil dibuat');
        }

        const dataHewan = [
            {
                nama: 'Sapi Limosin',
                jenis: 'Sapi',
                tanggal_lahir: '2024-05-12',
                harga: 18500000,
                status: 'tersedia'
            },
            {
                nama: 'Kambing Etawa',
                jenis: 'Kambing',
                tanggal_lahir: '2025-03-15',
                harga: 3500000,
                status: 'tersedia'
            },
            {
                nama: 'Domba Garut',
                jenis: 'Domba',
                tanggal_lahir: '2025-06-20',
                harga: 2800000,
                status: 'terjual'
            },
            {
                nama: 'Sapi Bali',
                jenis: 'Sapi',
                tanggal_lahir: '2024-02-10',
                harga: 14500000,
                status: 'tersedia'
            },
            {
                nama: 'Ayam Kampung',
                jenis: 'Ayam',
                tanggal_lahir: '2026-01-10',
                harga: 125000,
                status: 'tersedia'
            },
            {
                nama: 'Kambing Boer',
                jenis: 'Kambing',
                tanggal_lahir: '2025-08-15',
                harga: 4500000,
                status: 'terjual'
            }
        ];

        for (const hewan of dataHewan) {
            await db.Hewan.findOrCreate({
                where: {
                    nama: hewan.nama
                },
                defaults: hewan
            });
        }

        console.log('Seeder berhasil dijalankan');
    } catch (error) {
        console.error(error);
        process.exitCode = 1;
    } finally {
        await db.sequelize.close();
    }
}

seed();