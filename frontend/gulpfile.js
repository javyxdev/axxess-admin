//gulpfile.js
const gulp = require('gulp'),
    npmDist = require('gulp-npm-dist')

// Copy dependencies to ./public/libs/
function copy() {
    return gulp.src(npmDist(), {
            base: './node_modules'
        })
        .pipe(gulp.dest('../src/main/resources/static/vendor'));
};
exports.default = copy;