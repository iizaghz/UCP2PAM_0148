const { body } = require('express-validator');

exports.createHewan = [
    body('nama')
        .isString()
        .trim()
        .notEmpty()
        .withMessage('Nama hewan wajib diisi'),

    body('jenis')
        .isString()
        .trim()
        .notEmpty()
        .withMessage('Jenis hewan wajib diisi'),

    body('harga')
        .isInt({ min: 1, max: 2147483647 })
        .withMessage('Harga harus berupa bilangan bulat positif'),

    body('tanggal_lahir')
        .optional({ nullable: true })
        .isDate({ format: 'YYYY-MM-DD', strictMode: true })
        .withMessage('Format tanggal harus YYYY-MM-DD'),

    body('status')
        .optional()
        .isIn(['tersedia', 'terjual'])
        .withMessage('Status hewan tidak valid')
];