NB. Unrelated smoke test; the runner supplies the absolute path.
load 'idioms/core.ijs'
ok =: testCore ''
input =: 1!:1 < > 2 { ARGV
smoutput # input
smoutput 2 + 3
exit 0
